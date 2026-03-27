package com.exchange.ethereum.config;

import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.statemachine.data.jpa.JpaPersistingStateMachineInterceptor;
import org.springframework.statemachine.data.jpa.JpaStateMachineRepository;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;

import java.util.Map;

@Configuration
@EnableJpaRepositories({"org.springframework.statemachine.data.jpa", "com.exchange.ethereum.jpa.repository"})
@EntityScan({"org.springframework.statemachine.data.jpa", "com.exchange.ethereum.jpa.model"})
public class StateMachinePersisterConfig {

    @Bean
    public StateMachineRuntimePersister<UserState, EventType, String> stateMachineRuntimePersister(JpaStateMachineRepository jpaStateMachineRepository) {
        JpaPersistingStateMachineInterceptor<UserState, EventType, String> interceptor = new JpaPersistingStateMachineInterceptor<>(jpaStateMachineRepository);
        interceptor.setExtendedStateVariablesFunction(stateMachine -> Map.of());
        return interceptor;
    }
}
