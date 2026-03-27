package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.UserResult;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.service.StateMachineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.ERROR_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.HAS_ERROR_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static org.springframework.messaging.support.MessageBuilder.withPayload;
import static reactor.core.publisher.Mono.just;

@Slf4j
@Service
@RequiredArgsConstructor
public class StateService {

    private final UserMapper userMapper;
    private final UserService userService;
    private final StateMachineService<UserState, EventType> stateMachineService;

    @Transactional
    public Result processEvent(User user, Event event) {
        String id = String.valueOf(user.getId());
        var stateMachine = stateMachineService.acquireStateMachine(id);
        stateMachine.getExtendedState().getVariables().put(USER, user);
        stateMachine.getExtendedState().getVariables().put(EVENT_KEY, event);
        Result result = null;
        try {
            stateMachine.sendEvent(just(withPayload(event.getEventType()).build())).subscribe();
            if (stateMachine.getExtendedState().getVariables().containsKey(HAS_ERROR_KEY)) {
                Throwable error = (Throwable) stateMachine.getExtendedState().getVariables().get(ERROR_KEY);
                log.error("State machine had an exception when transition executed for session {}. Event {}",
                        id, event.getEventType(), error);
                throw new RuntimeException(String.format("State machine had an exception when transition executed for session %s: %s", id, error.getMessage()), error);
            }
            result = (Result) stateMachine.getExtendedState().getVariables().get(RESULT);
        } finally {
            stateMachineService.releaseStateMachine(id, true);
        }
        return result;
    }

    public Result initStateMachine(Long telegramId) {
        User user = userService.generateUser(telegramId);
        log.info("init state machine {}", user.getId());
        StateMachine<UserState, EventType> stateMachine = stateMachineService.acquireStateMachine(String.valueOf(user.getId()), false);
        stateMachine.getExtendedState().getVariables().put(USER, user);
        stateMachine.startReactively().block();
        stateMachineService.releaseStateMachine(String.valueOf(user.getId()), true);
        return new UserResult(userMapper.userToUserApi(user));
    }
}
