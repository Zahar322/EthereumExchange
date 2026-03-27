package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OfferRequest {

    private OfferApi offer;
    private Long telegramId;
}
