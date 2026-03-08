package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.AccountJpa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountJpa, Long> {
}
