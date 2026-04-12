package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class CryptoCurrencyApi implements Serializable {

    private Long id;
    private String address;
    private String symbol;
}
