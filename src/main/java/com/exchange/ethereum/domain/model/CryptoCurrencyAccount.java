package com.exchange.ethereum.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CryptoCurrencyAccount {

    private String privateKey;
    private String password;
    private String address;
    private CryptoNetwork cryptoNetwork;
    private List<CryptoBalance> balances;
}
