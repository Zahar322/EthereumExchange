package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OfferApi {

    private Long cryptoCurrencyId;
    private BigDecimal price;
    private BigDecimal minLimit;
    private BigDecimal maxLimit;
}
