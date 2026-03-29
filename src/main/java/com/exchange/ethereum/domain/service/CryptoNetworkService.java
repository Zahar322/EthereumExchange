package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.CryptoNetworkApi;
import com.exchange.ethereum.domain.mapper.CryptoNetworkMapper;
import com.exchange.ethereum.domain.model.CryptoNetwork;
import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import com.exchange.ethereum.jpa.repository.CryptoNetworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoNetworkService {

    private final CryptoNetworkMapper networkMapper;
    private final CryptoNetworkRepository repository;

    public List<CryptoNetworkJpa> findAll() {
        return repository.findAll();
    }

    public List<CryptoNetworkApi> getCryptoNetwork() {
        return findAll().stream()
                .map(networkMapper::cryptoNetworkJpaToCryptoNetworkWithoutCurrency)
                .map(networkMapper::cryptoNetworkToCryptoNetworkApi)
                .collect(Collectors.toList());
    }
}
