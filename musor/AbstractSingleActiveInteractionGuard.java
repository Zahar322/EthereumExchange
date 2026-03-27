package com.exchange.ethereum.musor;

import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import ru.vtb.omni.cc.client.model.ClientInteractionStatus;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.OperatorSession;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;

@Log4j2
public abstract class AbstractSingleActiveInteractionGuard extends AbstractOperatorSessionGuard {
    // It's forbidden to create SUSPENDED interaction if there are no ACTIVE interactions
    // It's forbidden to create more than 1 ACTIVE interaction
    // If event has not specified interaction status, it will be handled the right way
    protected boolean ensureSingleActiveInteraction(OperatorSession session, ClientInteractionStatus status, StateContext<OperatorState, SessionEventType> context) {
        if(status == ClientInteractionStatus.SUSPENDED && session.getActiveInteraction().isEmpty()) {
            var errorMsg = "Could not create suspended interaction while no interactions exist in session %s".formatted(session.getId());
            log.error(errorMsg);

            context.getExtendedState().getVariables().put(SessionFSM.HAS_ERROR_KEY, true);
            context.getExtendedState().getVariables().put(SessionFSM.ERROR_KEY, new IllegalArgumentException(errorMsg));
            return false;
        }

        if (status == ClientInteractionStatus.ACTIVE && session.getActiveInteraction().isPresent()) {
            var errorMsg = "Could not create active interaction while active interaction already exists in session %s".formatted(session.getId());
            log.error(errorMsg);

            context.getExtendedState().getVariables().put(SessionFSM.HAS_ERROR_KEY, true);
            context.getExtendedState().getVariables().put(SessionFSM.ERROR_KEY, new IllegalArgumentException(errorMsg));
            return false;
        }

        return true;
    }
}
