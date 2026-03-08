package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.CryptoCurrencyRateJpa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CryptoCurrencyRateRepository extends JpaRepository<CryptoCurrencyRateJpa, Long> {
}
