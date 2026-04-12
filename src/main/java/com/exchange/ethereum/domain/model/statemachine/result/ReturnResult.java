package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.domain.model.statemachine.event.Event;
import lombok.Getter;
import lombok.Setter;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.RETURN;

@Getter
@Setter
public class ReturnResult extends MessageResult {

    private Event event;
    private String buttonMessage;

    public ReturnResult(String message, String buttonMessage, Event event) {
        super(message, RETURN);
        this.buttonMessage = buttonMessage;
        this.event = event;
    }
}
