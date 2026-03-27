package com.exchange.ethereum.domain.model.statemachine.event;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.INIT;

public class InitEvent extends Event {

    @Override
    public EventType getEventType() {
        return INIT;
    }
}
