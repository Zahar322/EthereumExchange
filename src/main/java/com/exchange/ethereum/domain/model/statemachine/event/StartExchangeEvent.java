package com.exchange.ethereum.domain.model.statemachine.event;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.START_EXCHANGE;

public class StartExchangeEvent extends Event {

    @Override
    public EventType getEventType() {
        return START_EXCHANGE;
    }
}
