package com.exchange.ethereum.musor;

import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import ru.vtb.omni.cc.client.model.ClientSession;
import ru.vtb.omni.cc.experiments.service.ExperimentService;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.InteractionStartedEvent;
import ru.vtb.omni.cc.operator.model.OperatorSession;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;
import ru.vtb.omni.cc.publisher.service.ClientSessionPublisher;
import ru.vtb.omni.cc.storage.service.SessionStorageAdapter;

import java.util.List;

import static ru.vtb.omni.cc.client.service.ClientSessionService.isRecreateClientSessionRequired;

@Log4j2
public class StartInteractionAction extends AbstractStartInteractionAction {
    private final ExperimentService experimentService;
    private final SessionStorageAdapter sessionStorageAdapter;

    public StartInteractionAction(SessionStorageAdapter sessionStorageAdapter,
                                  ClientSessionPublisher clientSessionPublisher,
                                  ExperimentService experimentService) {
        super(clientSessionPublisher);
        this.experimentService = experimentService;
        this.sessionStorageAdapter = sessionStorageAdapter;
    }

    @Override
    protected void doExecute(OperatorSession session, StateContext<OperatorState, SessionEventType> context) {
        var sessionEvent = context.getExtendedState().get(SessionFSM.EVENT_KEY, InteractionStartedEvent.class);

        var clientSessionId = sessionStorageAdapter.createClientSession(session.getId());
        context.getExtendedState().getVariables().put(SessionFSM.CLIENT_SESSION_KEY, clientSessionId);

        var clientSession = new ClientSession();
        clientSession.setId(clientSessionId);


        clientSession.setType(sessionEvent.getSessionType());
        List<String> experiments = experimentService.getAllUserExperiments(session.getOperator().getLogin());
        clientSession.setExperiments(experiments);
        if (isRecreateClientSessionRequired(experiments)) {
            clientSession.setExternalId(clientSessionId);
        }

        var interaction = startClientInteraction(session, clientSession, sessionEvent.getStatus(), false, sessionEvent.getCall(), sessionEvent.getExt());
        log.debug("Start interaction {}", interaction);
    }
}
