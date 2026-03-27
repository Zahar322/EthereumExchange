package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import ru.vtb.omni.cc.client.model.*;
import ru.vtb.omni.cc.operator.model.OperatorSession;
import ru.vtb.omni.cc.publisher.service.ClientSessionPublisher;

import java.time.OffsetDateTime;
import java.util.*;

import static ru.vtb.omni.cc.client.model.ClientInteractionStatus.HOLD;

@RequiredArgsConstructor
public abstract class AbstractStartInteractionAction extends AbstractOperatorSessionAction {
    private final ClientSessionPublisher clientSessionPublisher;

    protected ClientInteraction startClientInteraction(OperatorSession session, ClientSession clientSession, ClientInteractionStatus status, boolean readOnly, Call call, Object ext) {
        var timestamp = OffsetDateTime.now();
        var interaction = new ClientInteraction();
        interaction.setStartedAt(timestamp);
        interaction.setOperatorSession(session);
        interaction.setCall(call);
        interaction.setExt(ext);
        interaction.setReadOnly(readOnly);

        var actualStatus = Optional.ofNullable(status)
                .orElseGet(() -> defaultStatus(session));
        interaction.setStatus(actualStatus);
        switch (actualStatus) {
            case ACTIVE -> interaction.setActivatedAt(timestamp);
            case SUSPENDED -> interaction.setSuspendedAt(timestamp);
        }

        interaction.setClientSession(clientSession);
        session.getInteractions().add(interaction);
        if (ext != null) {
            session.getInteractions().removeIf(clientInteraction -> {
                Object clientInteractionExt = clientInteraction.getExt();
                if (clientInteractionExt == null) {
                    return false;
                }
                Object chatId = ((Map) clientInteractionExt).get("chatId");
                Object newChatId = ((Map) ext).get("chatId");
                return Objects.equals(chatId, newChatId) && clientInteraction.getStatus() == HOLD;
            });
        }

        clientSessionPublisher.publish(interaction);

        return interaction;
    }

    private ClientInteractionStatus defaultStatus(OperatorSession session) {
        return session.getActiveInteraction().isPresent() ? ClientInteractionStatus.SUSPENDED : ClientInteractionStatus.ACTIVE;
    }
}
