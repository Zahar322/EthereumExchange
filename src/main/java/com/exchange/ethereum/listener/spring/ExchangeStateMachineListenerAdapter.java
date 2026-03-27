package com.exchange.ethereum.listener.spring;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;

import java.util.Map;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.ERROR_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.HAS_ERROR_KEY;
import static org.springframework.statemachine.StateContext.Stage.EVENT_NOT_ACCEPTED;

@Slf4j
public class ExchangeStateMachineListenerAdapter extends StateMachineListenerAdapter<UserState, EventType> {

    @Override
    public void stateMachineError(StateMachine<UserState, EventType> stateMachine, Exception exception) {
        log.error("state machine error ", exception);
        Map<Object, Object> variables = stateMachine.getExtendedState().getVariables();
        variables.put(HAS_ERROR_KEY, true);
        variables.put(ERROR_KEY, exception);
    }

    @Override
    public void stateContext(StateContext<UserState, EventType> stateMachine) {
        if (EVENT_NOT_ACCEPTED.equals(stateMachine.getStage())) {
            Map<Object, Object> variables = stateMachine.getExtendedState().getVariables();
            if (!variables.containsKey(ERROR_KEY)) {
                variables.put(HAS_ERROR_KEY, true);
                String message = String.format("Event %s does not trigger correct state changing from state %s", stateMachine.getEvent(), stateMachine.getSource().getId());
                variables.put(ERROR_KEY, new IllegalStateException(message));
            }
        }
    }
}
