package com.exchange.ethereum.domain.model;

import com.exchange.ethereum.jpa.model.OfferStatus;
import com.exchange.ethereum.jpa.model.OfferType;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class Offer implements Serializable {

    private Long id;
    private Account account;
    private CryptoCurrency cryptoCurrency;
    private AccountDetail accountDetail;
    private BigDecimal price;
    private BigDecimal minLimit;
    private BigDecimal maxLimit;
    private OfferType type;
    private OfferStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
