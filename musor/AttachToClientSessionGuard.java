package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import org.springframework.stereotype.Component;
import ru.vtb.omni.cc.client.model.ClientInteractionStatus;
import ru.vtb.omni.cc.client.service.ClientSessionService;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.*;

@Log4j2
@Component
@RequiredArgsConstructor
public class AttachToClientSessionGuard extends AbstractSingleActiveInteractionGuard {
    private final ClientSessionService clientSessionService;

    @Override
    protected boolean doEvaluate(OperatorSession session, StateContext<OperatorState, SessionEventType> context) {
        var sessionEvent = context.getExtendedState().get(SessionFSM.EVENT_KEY, ClientSessionAttachedEvent.class);

        if(!clientSessionService.existsById(sessionEvent.getClientSessionId())) {
            var errorMsg = "Could not find client session %s to attach to operator session %s".formatted(sessionEvent.getClientSessionId(), session.getId());
            log.error(errorMsg);

            context.getExtendedState().getVariables().put(SessionFSM.HAS_ERROR_KEY, true);
            context.getExtendedState().getVariables().put(SessionFSM.ERROR_KEY, new IllegalArgumentException(errorMsg));
            return false;
        }

        boolean clientSessionAttachedAlready = session.getInteractions().stream()
                .anyMatch(clientInteraction -> clientInteraction.getStatus() != ClientInteractionStatus.FINISHED &&
                        clientInteraction.getClientSession().getId().equals(sessionEvent.getClientSessionId()));
        if (clientSessionAttachedAlready) {
            var errorMsg = "Could not create interaction attached with client session %s because it is already in session %s".formatted(sessionEvent.getClientSessionId(), session.getId());
            log.error(errorMsg);

            context.getExtendedState().getVariables().put(SessionFSM.HAS_ERROR_KEY, true);
            context.getExtendedState().getVariables().put(SessionFSM.ERROR_KEY, new IllegalArgumentException(errorMsg));
            return false;
        }

        return ensureSingleActiveInteraction(session, sessionEvent.getStatus(), context);
    }
}
