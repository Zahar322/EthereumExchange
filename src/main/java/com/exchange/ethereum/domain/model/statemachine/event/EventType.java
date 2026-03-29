package com.exchange.ethereum.domain.model.statemachine.event;

public enum EventType {

    INIT,
    IDLE,
    BALANCE,
    START_EXCHANGE,
    BUY_EXCHANGE,
    SELL_EXCHANGE,
    NETWORK_CURRENCY,
    EXCHANGE_CURRENCY,
    OFFERS_LIST,
    CREATE_OFFER,
    SELL_OFFER,
    BUY_OFFER,
    FINISHED
}
