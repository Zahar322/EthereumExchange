package com.exchange.ethereum.config;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.listener.spring.ExchangeStateMachineListenerAdapter;
import com.exchange.ethereum.statemachine.factory.ActionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.statemachine.service.DefaultStateMachineService;
import org.springframework.statemachine.service.StateMachineService;

import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_GREETINGS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_SELL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_SELL_NETWORK_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.NO_OFFERS_MESSAGE;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableStateMachineFactory(contextEvents = false)
public class ExchangeStateMachineConfig extends StateMachineConfigurerAdapter<UserState, EventType> {

    public static final String USER = "user";
    public static final String EVENT_KEY = "event";
    public static final String HAS_ERROR_KEY = "hasError";
    public static final String ERROR_KEY = "error";
    public static final String RESULT = "result";

    private final ActionFactory actionFactory;
    private final StateMachineRuntimePersister<UserState, EventType, String> stateMachineRuntimePersister;

    @Bean
    public StateMachineService<UserState, EventType> stateMachineService(StateMachineFactory<UserState, EventType> stateMachineFactory) {
        return new DefaultStateMachineService<>(stateMachineFactory, stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<UserState, EventType> config) throws Exception {
        config.withConfiguration().listener(new ExchangeStateMachineListenerAdapter())
                .and().withPersistence().runtimePersister(stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineStateConfigurer<UserState, EventType> states) throws Exception {
        states.withStates()
                .initial(UserState.INIT)
                .state(UserState.INIT)
                .state(UserState.IDLE)
                .state(UserState.WORKING)
                .state(UserState.EXCHANGE)
                .choice(UserState.FINISHED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<UserState, EventType> transitions) throws Exception {
        transitions.withExternal()
                .source(UserState.IDLE).event(EventType.INIT).target(UserState.INIT)
                .action(actionFactory.init())
                .and()
                .withExternal()
                .source(UserState.INIT).event(EventType.IDLE).target(UserState.IDLE)
                .action(actionFactory.idle())
                .and()
                .withExternal()
                .source(UserState.IDLE).event(EventType.IDLE).target(UserState.IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(UserState.IDLE).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.IDLE).target(UserState.IDLE)
                .action(actionFactory.idle())

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.SELL_EXCHANGE)
                .action(actionFactory.cryptoNetwork(EXCHANGE_SELL_NETWORK_MESSAGE))

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.NETWORK_CURRENCY)
                .action(actionFactory.cryptoCurrency(EXCHANGE_SELL_MESSAGE))

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.OFFERS_LIST)
                .action(actionFactory.offer(NO_OFFERS_MESSAGE))

                .and()
                .withExternal()
                .source(UserState.IDLE).event(EventType.BUY_OFFER).target(UserState.WORKING)
                .and()
                .withExternal()
                .source(UserState.WORKING).event(EventType.FINISHED).target(UserState.FINISHED)
                .and()
                .withChoice()
                .source(UserState.FINISHED)
                .last(UserState.IDLE);
    }
}
