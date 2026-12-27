package com.exchange.ethereum.api.model;

import com.exchange.ethereum.jpa.model.OfferStatus;
import com.exchange.ethereum.jpa.model.OfferType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OfferApi {

    private Long id;
    private Long cryptoCurrencyId;
    private String cryptoCurrencySymbol;
    private BigDecimal price;
    private BigDecimal calculatedPrice;
    private BigDecimal minLimit;
    private BigDecimal maxLimit;
    private OfferType type;
    private OfferStatus status;
    private String accountDetail;
}
