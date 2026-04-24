package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.exchange.ethereum.utils.Constants.ETHEREUM_NETWORK;

@Getter
@Setter
public class Account implements Serializable {

    private Long id;
    private List<CryptoCurrencyAccount> cryptoAccounts;
    private List<AccountDetail> accountDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public List<CryptoCurrencyAccount> getCryptoAccounts() {
        if (cryptoAccounts == null) {
            cryptoAccounts = new ArrayList<>();
        }
        return cryptoAccounts;
    }

    public List<AccountDetail> getAccountDetails() {
        if (accountDetails == null) {
            accountDetails = new ArrayList<>();
        }
        return accountDetails;
    }

    public CryptoCurrencyAccount getEthereunAccount() {
        return getCryptoAccounts().stream()
                .filter(account -> ETHEREUM_NETWORK.equals(account.getCryptoNetwork().getName()))
                .findFirst()
                .orElse(null);
    }
}
