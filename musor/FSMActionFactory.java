package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.action.Actions;
import org.springframework.stereotype.Component;
import ru.vtb.omni.audit.lib.api.template.context.servlet.ServletAuditTemplate;
import ru.vtb.omni.cc.client.service.ClientSessionService;
import ru.vtb.omni.cc.client.service.FindClientService;
import ru.vtb.omni.cc.experiments.service.ExperimentService;
import ru.vtb.omni.cc.fsm.actions.*;
import ru.vtb.omni.cc.microfrontend.service.MicroFrontendConfigService;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;
import ru.vtb.omni.cc.operator.service.SessionService;
import ru.vtb.omni.cc.publisher.service.ClientSessionPublisher;
import ru.vtb.omni.cc.storage.service.SessionStorageAdapter;
import ru.vtb.omni.cc.streaming.service.StreamingService;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FSMActionFactory {
    private final MicroFrontendConfigService microFrontendConfigService;
    private final FindClientService findClientService;
    private final ClientSessionService clientSessionService;
    private final ClientSessionPublisher clientSessionPublisher;
    private final SessionStorageAdapter sessionStorageAdapter;
    private final StreamingService streamingService;
    private final SessionService sessionService;
    private final Optional<ServletAuditTemplate> auditTemplateOpt;
    private final ExperimentService experimentService;

    public Action<OperatorState, SessionEventType> init() {
        return new InitAction(microFrontendConfigService);
    }

    public Action<OperatorState, SessionEventType> cti(boolean active) {
        return errorCallingAction(new CTIMicroFrontendAction(active));
    }

    public Action<OperatorState, SessionEventType> interaction(boolean active) {
        return errorCallingAction(new InteractionMicroFrontendAction(active));
    }

    public Action<OperatorState, SessionEventType> startInteraction() {
        return errorCallingAction(new StartInteractionAction(sessionStorageAdapter, clientSessionPublisher, experimentService));
    }

    public Action<OperatorState, SessionEventType> resumeInteraction() {
        return errorCallingAction(new ResumeInteractionAction(clientSessionPublisher));
    }

    public Action<OperatorState, SessionEventType> attachToClientSession() {
        return errorCallingAction(new AttachToClientSessionAction(clientSessionService, clientSessionPublisher));
    }

    public Action<OperatorState, SessionEventType> deactivateServiceMode() {
        return errorCallingAction(new DeactivateServiceModeAction(microFrontendConfigService));
    }

    public Action<OperatorState, SessionEventType> activateInteraction() {
        return new ActivateInteractionAction(clientSessionPublisher);
    }

    public Action<OperatorState, SessionEventType> switchInteraction() {
        return errorCallingAction(new SwitchInteractionAction(clientSessionPublisher));
    }

    public Action<OperatorState, SessionEventType> holdInteraction() {
        return errorCallingAction(new HoldInteractionAction(clientSessionPublisher, streamingService, auditTemplateOpt));
    }

    public Action<OperatorState, SessionEventType> finishInteraction() {
        return errorCallingAction(new FinishInteractionAction(clientSessionPublisher, streamingService, auditTemplateOpt));
    }

    public Action<OperatorState, SessionEventType> finishAllInteractions() {
        return errorCallingAction(new FinishAllInteractionsAction(clientSessionPublisher, streamingService, auditTemplateOpt));
    }

    public Action<OperatorState, SessionEventType> findClient() {
        return errorCallingAction(new FindClientAction(findClientService));
    }

    public Action<OperatorState, SessionEventType> setOperator() {
        return errorCallingAction(new SetOperatorAction());
    }

    public Action<OperatorState, SessionEventType> finishSession() {
        return errorCallingAction(new FinishSessionAction());
    }

    public Action<OperatorState, SessionEventType> replicateOperatorSession() {
        return errorCallingAction(new ReplicateOperatorSessionAction(sessionService));
    }

    private Action<OperatorState, SessionEventType> errorCallingAction(Action<OperatorState, SessionEventType> action) {
        return Actions.errorCallingAction(
                action,
                context -> context.getStateMachine().setStateMachineError(context.getException())
        );
    }
}
