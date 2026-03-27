package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

@Slf4j
@RequiredArgsConstructor
public class InitAction implements Action<UserState, EventType> {

    private final UserService userService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
    }
}
