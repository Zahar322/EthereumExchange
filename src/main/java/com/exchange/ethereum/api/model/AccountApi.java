package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class AccountApi {

    private Long id;
    private List<CryptoCurrencyAccountApi> cryptoAccounts;

    public List<CryptoCurrencyAccountApi> getCryptoAccounts() {
        if (cryptoAccounts == null) {
            cryptoAccounts = new ArrayList<>();
        }
        return cryptoAccounts;
    }
}
