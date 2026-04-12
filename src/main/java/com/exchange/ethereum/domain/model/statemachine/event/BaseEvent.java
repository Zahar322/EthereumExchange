package com.exchange.ethereum.domain.model.statemachine.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BaseEvent extends Event {

    public BaseEvent(EventType eventType) {
        super(eventType);
    }

    public BaseEvent(String input, EventType eventType) {
        super(input, eventType);
    }


    public BaseEvent(Long entityId, EventType eventType) {
        super(entityId, eventType);
    }
}
