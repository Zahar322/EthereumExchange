package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.statemachine.service.DefaultStateMachineService;
import org.springframework.statemachine.service.StateMachineService;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;

import java.util.List;

import static org.springframework.statemachine.StateContext.Stage.EVENT_NOT_ACCEPTED;

@Log4j2
@Configuration
@RequiredArgsConstructor
@EnableStateMachineFactory(contextEvents = false)
public class SessionFSM extends StateMachineConfigurerAdapter<OperatorState, SessionEventType> {
    public static final String OPERATOR_SESSION_KEY = "OPERATOR_SESSION";
    public static final String CLIENT_SESSION_KEY = "CLIENT_SESSION";
    public static final String EVENT_KEY = "EVENT";
    public static final String HAS_ERROR_KEY = "HAS_ERROR";
    public static final String ERROR_KEY = "ERROR";

    private final FSMActionFactory af;
    private final FSMGuardRegister gr;
    private final StateMachineRuntimePersister<OperatorState, SessionEventType, String> stateMachineRuntimePersister;

    @Bean
    public StateMachineService<OperatorState, SessionEventType> stateMachineService(StateMachineFactory<OperatorState, SessionEventType> stateMachineFactory) {
        return new DefaultStateMachineService<>(stateMachineFactory, stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<OperatorState, SessionEventType> config)
            throws Exception {
        config.withConfiguration().listener(
                new StateMachineListenerAdapter<>() {
                    @Override
                    public void stateMachineError(StateMachine<OperatorState, SessionEventType> stateMachine, Exception exception) {
                        var stateMachineVariables = stateMachine.getExtendedState().getVariables();
                        stateMachineVariables.put(HAS_ERROR_KEY, true);
                        stateMachineVariables.put(ERROR_KEY, exception);
                    }

                    @Override
                    public void stateContext(StateContext<OperatorState, SessionEventType> stateMachine) {
                        if (EVENT_NOT_ACCEPTED.equals(stateMachine.getStage())) {
                            var stateMachineVariables = stateMachine.getExtendedState().getVariables();
                            if (!stateMachineVariables.containsKey(ERROR_KEY)) {
                                stateMachineVariables.put(HAS_ERROR_KEY, true);
                                stateMachineVariables.put(ERROR_KEY, new IllegalStateException(String.format("Event %s does not trigger correct state changing from state %s", stateMachine.getEvent(), stateMachine.getSource().getId())));
                            }
                        }
                    }
                }
        ).and().withPersistence().runtimePersister(stateMachineRuntimePersister);
    }


    @Override
    public void configure(StateMachineStateConfigurer<OperatorState, SessionEventType> states) throws Exception {
        states.withStates()
                .initial(OperatorState.IDLE, af.init())
                .choice(OperatorState.INTERACTION_FINISHING)
                .state(OperatorState.IDLE, List.of(af.cti(true), af.interaction(true)), List.of())
                .state(OperatorState.READY_TO_WORK, List.of(af.cti(true), af.interaction(true)), List.of())
                .state(OperatorState.WORKING, List.of(af.cti(true), af.interaction(true)), List.of())
                .state(OperatorState.OFFLINE, List.of(af.cti(false), af.interaction(false), af.finishSession()), List.of());
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<OperatorState, SessionEventType> transitions)
            throws Exception {
        transitions
                .withExternal()
                .source(OperatorState.OFFLINE).event(SessionEventType.SESSION_REACTIVATED).target(OperatorState.IDLE)

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.SERVICE_MODE_ACTIVATED).target(OperatorState.READY_TO_WORK)
                .action(af.setOperator())

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.MICRO_FRONTEND_SWITCH).target(OperatorState.IDLE)

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.LOGOUT).target(OperatorState.OFFLINE)

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.REPLICATE).target(OperatorState.WORKING)
                .action(af.replicateOperatorSession())

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.INTERACTION_STARTED).target(OperatorState.WORKING)
                .guard(gr.getStartInteractionGuard())
                .action(af.startInteraction())
                .action(af.findClient())

                .and()
                .withExternal()
                .source(OperatorState.IDLE).event(SessionEventType.INTERACTION_RESUME).target(OperatorState.WORKING)
                .action(af.resumeInteraction())

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.MICRO_FRONTEND_SWITCH).target(OperatorState.READY_TO_WORK)

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.INTERACTION_STARTED).target(OperatorState.WORKING)
                .guard(gr.getStartInteractionGuard())
                .action(af.startInteraction())
                .action(af.findClient())

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.INTERACTION_RESUME).target(OperatorState.WORKING)
                .action(af.resumeInteraction())

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.CLIENT_SESSION_ATTACHED).target(OperatorState.WORKING)
                .guard(gr.getAttachToClientSessionGuard())
                .action(af.attachToClientSession())

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.SERVICE_MODE_DEACTIVATED).target(OperatorState.IDLE)
                .action(af.deactivateServiceMode())

                .and()
                .withExternal()
                .source(OperatorState.READY_TO_WORK).event(SessionEventType.LOGOUT).target(OperatorState.OFFLINE)

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.INTERACTION_FINISHED).target(OperatorState.INTERACTION_FINISHING)
                .guard(gr.getFinishInteractionGuard())
                .action(af.finishInteraction())
                .action(af.activateInteraction())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.INTERACTION_HOLD).target(OperatorState.INTERACTION_FINISHING)
                .guard(gr.getHoldInteractionGuard())
                .action(af.holdInteraction())
                .action(af.activateInteraction())

                .and()
                .withChoice()
                .source(OperatorState.INTERACTION_FINISHING)
                .first(OperatorState.READY_TO_WORK, gr.getNoClientSessionsGuard())
                .last(OperatorState.WORKING)

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.INTERACTION_STARTED).target(OperatorState.WORKING)
                .guard(gr.getStartInteractionGuard())
                .action(af.startInteraction())
                .action(af.findClient())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.INTERACTION_RESUME).target(OperatorState.WORKING)
                .action(af.resumeInteraction())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.CLIENT_SESSION_ATTACHED).target(OperatorState.WORKING)
                .guard(gr.getAttachToClientSessionGuard())
                .action(af.attachToClientSession())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.INTERACTION_SWITCHED).target(OperatorState.WORKING)
                .guard(gr.getSwitchInteractionGuard())
                .action(af.switchInteraction())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.SERVICE_MODE_DEACTIVATED).target(OperatorState.IDLE)
                .action(af.finishAllInteractions())
                .action(af.deactivateServiceMode())

                .and()
                .withExternal()
                .source(OperatorState.WORKING).event(SessionEventType.LOGOUT).target(OperatorState.OFFLINE)
                .action(af.finishAllInteractions());
    }
}
