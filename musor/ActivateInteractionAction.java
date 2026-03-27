package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import ru.vtb.omni.cc.client.model.ClientInteraction;
import ru.vtb.omni.cc.client.model.ClientInteractionStatus;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.*;
import ru.vtb.omni.cc.publisher.service.ClientSessionPublisher;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.UUID;

import static ru.vtb.omni.cc.client.model.ClientInteractionStatus.FINISHED;
import static ru.vtb.omni.cc.client.model.ClientInteractionStatus.HOLD;

@Log4j2
@RequiredArgsConstructor
public class ActivateInteractionAction extends AbstractOperatorSessionAction {
    private final ClientSessionPublisher clientSessionPublisher;

    @Override
    protected void doExecute(OperatorSession session, StateContext<OperatorState, SessionEventType> context) {
        var sessionEvent = context.getExtendedState().get(SessionFSM.EVENT_KEY, SessionEvent.class);
        log.debug("Activate interaction event: {}", sessionEvent);

        if (session.getActiveInteraction().isPresent()
                || session.getInteractions().stream()
                .noneMatch(clientInteraction -> clientInteraction.getStatus() != FINISHED && clientInteraction.getStatus() != HOLD)) {
            log.debug("No active or not finished interactions for session {}", session.getId());
            return;
        }

        UUID activatedClientSessionId = getActivatedClientSessionId(sessionEvent);
        UUID finishedClientSessionId = getFinishedClientSessionId(sessionEvent);
        log.debug("Activated clientSessionId for operator session {} is {}", session.getId(), activatedClientSessionId);
        ClientInteraction clientInteraction;
        if (activatedClientSessionId != null) {
            clientInteraction = session.getInteractions().stream()
                    .filter(interaction -> interaction.getClientSession().getId().equals(activatedClientSessionId)
                            && interaction.getStatus() != FINISHED && interaction.getStatus() != HOLD)
                    .findAny()
                    .orElseThrow(() -> {
                        // Should be never on this point because of guards
                        log.error("Could not find client session {} to activate in operator session {}", activatedClientSessionId, session.getId());
                        return new IllegalArgumentException();
                    });
        } else {
            clientInteraction = session.getInteractions().stream()
                    .filter(interaction -> interaction.getStatus() != FINISHED && interaction.getStatus() != HOLD
                            && !interaction.getClientSession().getId().equals(finishedClientSessionId))
                    .min(Comparator.comparing(ClientInteraction::getStartedAt))
                    .orElseThrow(); // Should be never on this point because of first check in the method
        }

        clientInteraction.setSuspendedAt(null);
        clientInteraction.setStatus(ClientInteractionStatus.ACTIVE);
        clientInteraction.setActivatedAt(OffsetDateTime.now());

        log.debug("Next active client session is {} for session {}", clientInteraction.getClientSession().getId(), session.getId());
        clientSessionPublisher.publish(clientInteraction);
    }

    private UUID getActivatedClientSessionId(SessionEvent sessionEvent) {
        if (sessionEvent instanceof InteractionFinishedAbstractEvent interactionFinishedEvent) {
            if (interactionFinishedEvent.getClientSessionId().equals(interactionFinishedEvent.getActivatedClientSessionId())) {
                log.warn("Cannot activate finished client session {}.", interactionFinishedEvent.getClientSessionId());
                return null;
            }
            return interactionFinishedEvent.getActivatedClientSessionId();
        } else {
            return null;
        }
    }

    private UUID getFinishedClientSessionId(SessionEvent sessionEvent) {
        if (sessionEvent instanceof InteractionFinishedAbstractEvent interactionFinishedEvent) {
            return interactionFinishedEvent.getClientSessionId();
        } else {
            return null;
        }
    }
}
