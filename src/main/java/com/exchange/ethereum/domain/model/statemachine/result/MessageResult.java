package com.exchange.ethereum.domain.model.statemachine.result;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageResult extends Result {

    private String message;

    public MessageResult(String message) {
        this.message = message;
    }

    @Override
    public ResultType getResultType() {
        return ResultType.MESSAGE;
    }
}
