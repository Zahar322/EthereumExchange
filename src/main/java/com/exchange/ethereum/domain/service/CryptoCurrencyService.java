package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.CryptoCurrencyApi;
import com.exchange.ethereum.domain.mapper.CryptoCurrencyMapper;
import com.exchange.ethereum.jpa.repository.CryptoCurrencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoCurrencyService {

    private final CryptoCurrencyMapper cryptoCurrencyMapper;
    private final CryptoCurrencyRepository cryptoCurrencyRepository;

    public List<CryptoCurrencyApi> findAllByNetworkId(Long networkId) {
        return cryptoCurrencyRepository.findAllByCryptoNetwork_Id(networkId).stream()
                .map(cryptoCurrencyMapper::cryptoCurrencyJpaToCryptoCurrency)
                .map(cryptoCurrencyMapper::cryptoCurrencyToCryptoCurrencyApi)
                .collect(Collectors.toList());
    }

    public CryptoCurrencyApi findById(Long id) {
        return cryptoCurrencyRepository.findById(id)
                .map(cryptoCurrencyMapper::cryptoCurrencyJpaToCryptoCurrency)
                .map(cryptoCurrencyMapper::cryptoCurrencyToCryptoCurrencyApi)
                .orElseThrow(() -> new IllegalStateException(String.format("crypto currency not found with %s", id)));
    }
}
