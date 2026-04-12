package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CryptoNetwork implements Serializable {

    private Long id;
    private String name;
    private List<CryptoCurrency> cryptoCurrencies;

    public List<CryptoCurrency> getCryptoCurrencies() {
        if (cryptoCurrencies == null) {
            cryptoCurrencies = new ArrayList<>();
        }
        return cryptoCurrencies;
    }
}
