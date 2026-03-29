package com.exchange.ethereum.domain.model.statemachine.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BaseEvent.class, name = "base"),
})
@Getter
@Setter
@NoArgsConstructor
public abstract class Event {

    @JsonProperty("id")
    private Long entityId;
    private EventType eventType;

    public Event(EventType eventType) {
        this.eventType = eventType;
    }

    public Event(Long entityId, EventType eventType) {
        this.entityId = entityId;
        this.eventType = eventType;
    }
}
