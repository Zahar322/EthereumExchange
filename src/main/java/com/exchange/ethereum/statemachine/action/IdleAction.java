package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.UserResult;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;

@Slf4j
@RequiredArgsConstructor
public class IdleAction implements Action<UserState, EventType> {

    private final UserMapper userMapper;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("call idle for user {}", user.getTelegramId());
        Result result = new UserResult(userMapper.userToUserApi(user));
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
