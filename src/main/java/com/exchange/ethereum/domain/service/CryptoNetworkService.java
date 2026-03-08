package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import com.exchange.ethereum.jpa.repository.CryptoNetworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CryptoNetworkService {

    private final CryptoNetworkRepository repository;

    public List<CryptoNetworkJpa> findAll() {
        return repository.findAll();
    }
}
