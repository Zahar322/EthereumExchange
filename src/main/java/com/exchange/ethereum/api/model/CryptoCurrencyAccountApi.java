package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CryptoCurrencyAccountApi {

    private String address;
    private CryptoNetworkApi cryptoNetwork;
    private List<CryptoBalanceApi> balances;
}
