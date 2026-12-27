package com.exchange.ethereum.jpa.model;

import java.io.Serializable;

public enum EscrowStatus implements Serializable {

    LOCKED,
    RELEASED,
    REFUNDED
}
