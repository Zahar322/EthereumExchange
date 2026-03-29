package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.CryptoCurrencyJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CryptoCurrencyRepository extends JpaRepository<CryptoCurrencyJpa, Long> {

    List<CryptoCurrencyJpa> findAllByCryptoNetwork_Id(Long cryptoNetworkId);
}
