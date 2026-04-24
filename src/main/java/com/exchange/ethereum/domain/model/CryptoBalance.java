package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CryptoBalance implements Serializable {

    private BigDecimal balance;
    private CryptoCurrency cryptoCurrency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
