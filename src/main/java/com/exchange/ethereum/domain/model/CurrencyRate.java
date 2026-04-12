package com.exchange.ethereum.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyRate implements Serializable {

    private String from;
    private String to;
    private BigDecimal rate;
}
