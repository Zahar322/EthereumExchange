package com.exchange.ethereum.domain.model.statemachine.result;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MessageResult extends Result {

    private String message;
    private ResultType type;

    public MessageResult(String message, ResultType resultType) {
        this.message = message;
        this.type = resultType;
    }

    @Override
    public ResultType getResultType() {
        return type;
    }
}
