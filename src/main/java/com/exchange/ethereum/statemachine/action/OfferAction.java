package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.OfferResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.util.List;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;

@Slf4j
@RequiredArgsConstructor
public class OfferAction implements Action<UserState, EventType> {

    private final String message;
    private final OfferService offerService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        log.info("process offer action");
        User user = (User) context.getExtendedState().getVariables().get(USER);
        List<OfferApi> offers = offerService.findAllByAccountId(user.getAccount().getId());
        String resultMessage = offers.isEmpty() ? message : "📋 Мои объявления";
        Result result = new OfferResult(resultMessage, offers);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
