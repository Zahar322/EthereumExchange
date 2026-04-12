package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.ACCOUNT_DETAILS;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class SelectAccountDetailsTypeAction implements Action<UserState, EventType> {

    private final String message;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process select account details action, event type {}", event.getEventType());
        EventType eventType = event.getEventType();
        AccountDetail accountDetail = createAccountDetails(eventType);
        Result result = new MessageResult(message, MESSAGE);
        context.getExtendedState().getVariables().put(RESULT, result);
        context.getExtendedState().getVariables().put(ACCOUNT_DETAILS, accountDetail);
    }

    private AccountDetail createAccountDetails(EventType eventType) {
        if (eventType == EventType.ADD_BANK_ACCOUNT) {
            return new BankAccount();
        }
        if (eventType == EventType.ADD_CREDIT_CARD) {
            return new CreditCard();
        }
        throw new IllegalStateException(String.format("Account details not support by event %s", eventType));
    }
}
