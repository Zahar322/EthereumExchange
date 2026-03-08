package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CryptoBalance {

    private BigDecimal balance;
    private CryptoCurrency cryptoCurrency;
}
