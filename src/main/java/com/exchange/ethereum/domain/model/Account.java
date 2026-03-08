package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import static com.exchange.ethereum.utils.Constants.ETHEREUM_NETWORK;

@Getter
@Setter
public class Account {

    private Long id;
    private List<CryptoCurrencyAccount> cryptoAccounts;

    public List<CryptoCurrencyAccount> getCryptoAccounts() {
        if (cryptoAccounts == null) {
            cryptoAccounts = new ArrayList<>();
        }
        return cryptoAccounts;
    }

    public CryptoCurrencyAccount getEthereunAccount() {
        return getCryptoAccounts().stream()
                .filter(account -> ETHEREUM_NETWORK.equals(account.getCryptoNetwork().getName()))
                .findFirst()
                .orElse(null);
    }
}
