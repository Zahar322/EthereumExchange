package com.exchange.ethereum.jpa.model;

import java.io.Serializable;

public enum DealStatus implements Serializable {

    AWAITING_PAYMENT,
    PAID,
    COMPLETED,
    CANCELLED
}
