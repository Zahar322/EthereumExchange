package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.OfferApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.BUY_OFFERS;

@Getter
@Setter
@NoArgsConstructor
public class BuyOfferResult extends Result {

    private String message;
    private List<OfferApi> offers;

    public BuyOfferResult(String message, List<OfferApi> offers) {
        this.message = message;
        this.offers = offers;
    }

    @Override
    public ResultType getResultType() {
        return BUY_OFFERS;
    }
}
