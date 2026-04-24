package com.exchange.ethereum.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoCurrencyAccount implements Serializable {

    private String privateKey;
    private String password;
    private String address;
    private CryptoNetwork cryptoNetwork;
    private List<CryptoBalance> balances;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
