package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CryptoCurrency {

    private Long id;
    private String address;
    private String symbol;
    private Integer decimals;
    private CurrencyRate currencyRate;
}
