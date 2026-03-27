package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreditCard extends AccountDetail {

    private String cardNumber;
    private String cardHolder;
}
