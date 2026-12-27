package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.DealApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.DEAL;

@Getter
@Setter
@NoArgsConstructor
public class DealResult extends Result {

    private String message;
    private DealApi deal;
    private String role;

    public DealResult(String message, DealApi deal, String role) {
        this.message = message;
        this.deal = deal;
        this.role = role;
    }

    @Override
    public ResultType getResultType() {
        return DEAL;
    }
}
