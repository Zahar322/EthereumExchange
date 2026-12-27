package com.exchange.ethereum.domain.model;

import com.exchange.ethereum.jpa.model.DealStatus;
import com.exchange.ethereum.jpa.model.EscrowStatus;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class Deal implements Serializable {

    private Long id;
    private Long offerId;
    private Long buyerAccountId;
    private Long sellerAccountId;
    private CryptoCurrency cryptoCurrency;
    private BigDecimal price;
    private BigDecimal cryptoAmount;
    private BigDecimal fiatAmount;
    private DealStatus status;
    private EscrowStatus escrowStatus;
    private String paymentDetails;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
