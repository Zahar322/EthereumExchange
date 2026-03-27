package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.AccountDetailJpa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountDetailRepository extends JpaRepository<AccountDetailJpa, Long> {
}
