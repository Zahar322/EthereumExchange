package com.exchange.ethereum.domain.model.statemachine;

public enum UserState {

    INIT,
    IDLE,
    START_EXCHANGE,
    SELL,
    BUY,
    BUY_OFFERS,
    OFFER_AMOUNT,
    DEAL_CONFIRM,
    EXCHANGE,
    CREATE_OFFER,
    SETUP_OFFER_LIMIT,
    CONFIRM_OFFER,
    CREATE_ACCOUNT_DETAILS,
    CREATE_CREDIT_CARD,
    CREATE_BANK_ACCOUNT,
    ADD_BANK_NAME,
    PREVIEW_ACCOUNT_DETAILS,
    WORKING,
    SOME_STATE,
    FINISHED
}
