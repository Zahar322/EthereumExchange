package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreditCardApi extends AccountDetailApi {

    private String cardNumber;
    private String cardHolder;
}
