package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.BankAccount;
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
import static com.exchange.ethereum.utils.Constants.TelegramMessages.ENTER_BANK_NAME_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class AddBankAccountAction implements Action<UserState, EventType> {

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process add bank action, event type {}", event.getEventType());
        BankAccount bankAccount = (BankAccount) context.getExtendedState().getVariables().get(ACCOUNT_DETAILS);
        bankAccount.setBankAccount(event.getInput());
        Result result = new MessageResult(ENTER_BANK_NAME_MESSAGE, MESSAGE);
        context.getExtendedState().getVariables().put(RESULT, result);
        context.getExtendedState().getVariables().put(ACCOUNT_DETAILS, bankAccount);
    }
}
