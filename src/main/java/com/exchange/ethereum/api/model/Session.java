package com.exchange.ethereum.api.model;

import com.exchange.ethereum.domain.model.statemachine.event.Event;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class Session implements Serializable {

    private Event initEvent;
    private CryptoCurrencyApi cryptoCurrency;
}
