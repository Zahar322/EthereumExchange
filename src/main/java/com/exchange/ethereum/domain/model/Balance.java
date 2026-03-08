package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Balance {

    private CryptoBalance cryptoBalance;
    private CurrencyRate currencyRate;
}
