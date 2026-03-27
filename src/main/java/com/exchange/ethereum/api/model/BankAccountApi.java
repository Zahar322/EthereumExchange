package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountApi extends AccountDetailApi {

    private String bankAccount;
    private String bankName;
}
