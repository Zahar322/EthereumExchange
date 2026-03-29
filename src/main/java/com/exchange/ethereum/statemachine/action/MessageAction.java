package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;

@Slf4j
@RequiredArgsConstructor
public class MessageAction implements Action<UserState, EventType> {

    private final String message;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Result result = new MessageResult(message);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
