package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccount extends AccountDetail {

    private String bankAccount;
    private String bankName;
}
