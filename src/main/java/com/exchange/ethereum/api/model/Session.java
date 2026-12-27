package com.exchange.ethereum.api.model;

import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class Session implements Serializable {

    private Event initEvent;
    private CryptoCurrencyApi cryptoCurrency;
    private AccountDetail accountDetail;
    private Offer offer;
    private Offer buyOffer;
    private BigDecimal fiatAmount;
    private BigDecimal cryptoAmount;
    private BigDecimal unitPrice;
}
