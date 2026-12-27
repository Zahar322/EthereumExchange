package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.utils.Constants.EVENT_TO_RESULT;

@Slf4j
@RequiredArgsConstructor
public class MessageAction implements Action<UserState, EventType> {

    private final String message;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process message action, event type {}", event.getEventType());
        Result result = new MessageResult(message, EVENT_TO_RESULT.getOrDefault(event.getEventType(), com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE));
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
