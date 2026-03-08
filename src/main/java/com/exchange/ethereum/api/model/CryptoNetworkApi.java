package com.exchange.ethereum.api.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CryptoNetworkApi {

    private Long id;
    private String name;
//    private List<CryptoCurrencyApi> cryptoCurrencies;
//
//    public List<CryptoCurrencyApi> getCryptoCurrencies() {
//        if (cryptoCurrencies == null) {
//            cryptoCurrencies = new ArrayList<>();
//        }
//        return cryptoCurrencies;
//    }
}
