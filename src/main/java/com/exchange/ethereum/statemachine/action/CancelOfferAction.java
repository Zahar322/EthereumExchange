package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.OfferResult;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.util.List;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.OFFER_CANCELLED_SUCCESS_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class CancelOfferAction implements Action<UserState, EventType> {

    private final OfferService offerService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("cancel offer {} for user {}", event.getEntityId(), user.getTelegramId());
        String message;
        try {
            offerService.cancelOffer(event.getEntityId(), user.getTelegramId());
            message = String.format(OFFER_CANCELLED_SUCCESS_MESSAGE, event.getEntityId());
        } catch (Exception e) {
            message = "Не удалось отменить объявление: " + e.getMessage();
        }
        List<OfferApi> offers = offerService.findAllByAccountId(user.getAccount().getId());
        context.getExtendedState().getVariables().put(RESULT, new OfferResult(message, offers));
    }
}
