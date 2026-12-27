package com.exchange.ethereum.domain.model.statemachine.event;

import java.io.Serializable;

public enum EventType implements Serializable {

    INIT,
    INPUT,
    BALANCE,
    START_EXCHANGE,
    BUY,
    SELL,
    NETWORK,
    NETWORK_CURRENCY,
    CRYPTO_CURRENCY,
    ACCOUNT_DETAILS,
    ADD_ACCOUNT_DETAILS,
    ADD_CREDIT_CARD,
    CONFIRM_OFFER,
    CANCEL_OFFER,
    ADD_BANK_ACCOUNT,
    CONFIRM_CREATE_ACCOUNT_DETAILS,
    RETURN_SELL_OFFER,
    EXCHANGE_CURRENCY,
    OFFERS_LIST,
    CREATE_OFFER,
    SELL_OFFER,
    BUY_OFFER,
    CONFIRM_DEAL,
    CANCEL_DEAL,
    BUYER_PAID,
    SELLER_RELEASE,
    OPEN_DEAL,
    REPORT,
    FINISHED
}
