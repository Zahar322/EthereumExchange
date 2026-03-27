package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CryptoBalanceApi {

    private BigDecimal balance;
    private CryptoCurrencyApi cryptoCurrency;
    private BigDecimal fiatBalance;
    private String fiatCurrency;
}
