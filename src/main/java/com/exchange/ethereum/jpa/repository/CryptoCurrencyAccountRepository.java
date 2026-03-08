package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.CryptoCurrencyAccountJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CryptoCurrencyAccountRepository extends JpaRepository<CryptoCurrencyAccountJpa, Long> {

    Optional<CryptoCurrencyAccountJpa> findByAddress(String address);
}
