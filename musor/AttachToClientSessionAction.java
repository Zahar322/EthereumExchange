package com.exchange.ethereum.musor;

import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import ru.vtb.omni.cc.client.service.ClientSessionService;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.*;
import ru.vtb.omni.cc.publisher.service.ClientSessionPublisher;

@Log4j2
public class AttachToClientSessionAction extends AbstractStartInteractionAction {
    private final ClientSessionService clientSessionService;

    public AttachToClientSessionAction(ClientSessionService clientSessionService, ClientSessionPublisher clientSessionPublisher) {
        super(clientSessionPublisher);
        this.clientSessionService = clientSessionService;
    }

    @Override
    protected void doExecute(OperatorSession session, StateContext<OperatorState, SessionEventType> context) {
        var sessionEvent = context.getExtendedState().get(SessionFSM.EVENT_KEY, ClientSessionAttachedEvent.class);

        var clientSession = clientSessionService.findById(sessionEvent.getClientSessionId())
                .orElseThrow(); // Should be never on this point because of guards

        var interaction = startClientInteraction(session, clientSession, sessionEvent.getStatus(), sessionEvent.isReadOnly(), sessionEvent.getCall(), sessionEvent.getExt());
        log.debug("Attach to clint session {} with interaction {}", sessionEvent.getClientSessionId(), interaction);
    }
}
