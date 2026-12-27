package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.BuyOfferResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.util.List;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.NO_BUY_OFFERS_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class BuyOffersAction implements Action<UserState, EventType> {

    private final String message;
    private final OfferService offerService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("process buy offers action, currency {}", event.getEntityId());
        List<OfferApi> offers = offerService.findActiveByCurrency(event.getEntityId(), user.getAccount().getId());
        Result result = new BuyOfferResult(offers.isEmpty() ? NO_BUY_OFFERS_MESSAGE : message, offers);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
