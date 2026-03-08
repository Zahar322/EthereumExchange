package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CryptoNetworkRepository extends JpaRepository<CryptoNetworkJpa, Long> {

    CryptoNetworkJpa findByName(String name);
}
