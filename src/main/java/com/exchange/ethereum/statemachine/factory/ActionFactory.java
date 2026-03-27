package com.exchange.ethereum.statemachine.factory;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.service.UserService;
import com.exchange.ethereum.statemachine.action.IdleAction;
import com.exchange.ethereum.statemachine.action.InitAction;
import lombok.RequiredArgsConstructor;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActionFactory {

    private final UserMapper userMapper;
    private final UserService userService;

    public Action<UserState, EventType> init() {
        return new InitAction(userService);
    }

    public Action<UserState, EventType> idle() {
        return new IdleAction(userMapper);
    }
}
