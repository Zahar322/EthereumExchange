package com.exchange.ethereum.domain.model.statemachine.result;

import java.io.Serializable;

public abstract class Result implements Serializable {

    public abstract ResultType getResultType();
}
