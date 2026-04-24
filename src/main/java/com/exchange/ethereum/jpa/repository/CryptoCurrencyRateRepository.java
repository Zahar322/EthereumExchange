package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.CryptoCurrencyRateJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CryptoCurrencyRateRepository extends JpaRepository<CryptoCurrencyRateJpa, Long> {

    Optional<CryptoCurrencyRateJpa> findByCryptoCurrency_Id(Long currencyId);
}
