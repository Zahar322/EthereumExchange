package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.OfferApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OfferResult extends Result {

    private String message;
    private List<OfferApi> offers;

    public OfferResult(String message, List<OfferApi> offers) {
        this.message = message;
        this.offers = offers;
    }

    @Override
    public ResultType getResultType() {
        return ResultType.OFFERS;
    }
}
