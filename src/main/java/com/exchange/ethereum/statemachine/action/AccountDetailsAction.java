package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.AccountDetailResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.CryptoCurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.RETURN_SELL_OFFER;

@Slf4j
@RequiredArgsConstructor
public class AccountDetailsAction implements Action<UserState, EventType> {

    private final String message;
    private final CryptoCurrencyService cryptoCurrencyService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process account details action, event type {}", event.getEventType());
        Session session = new Session();
        Event initEvent = new BaseEvent(event.getEntityId(), RETURN_SELL_OFFER);
        session.setInitEvent(initEvent);
        session.setCryptoCurrency(cryptoCurrencyService.findById(event.getEntityId()));
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Result result = new AccountDetailResult(String.format(message, session.getCryptoCurrency().getSymbol()), user.getAccount().getAccountDetails());
        context.getExtendedState().getVariables().put(SESSION, session);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
