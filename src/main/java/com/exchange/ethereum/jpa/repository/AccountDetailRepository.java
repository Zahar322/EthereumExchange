package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.AccountDetailJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountDetailRepository extends JpaRepository<AccountDetailJpa, Long> {

    Optional<AccountDetailJpa> findByAccount_IdAndId(long accountId, long id);
}
