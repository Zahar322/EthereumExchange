package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class CryptoCurrency implements Serializable {

    private Long id;
    private String address;
    private String symbol;
    private Integer decimals;
    private CurrencyRate currencyRate;
}
