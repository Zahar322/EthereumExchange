package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class Offer {

    private Account account;
    private CryptoCurrency cryptoCurrency;
    private BigDecimal price;
    private BigDecimal minLimit;
    private BigDecimal maxLimit;
}
