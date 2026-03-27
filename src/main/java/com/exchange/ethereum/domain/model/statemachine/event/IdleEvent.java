package com.exchange.ethereum.domain.model.statemachine.event;

public class IdleEvent extends Event {

    @Override
    public EventType getEventType() {
        return EventType.IDLE;
    }
}
