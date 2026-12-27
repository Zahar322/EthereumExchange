package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.EscrowJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EscrowRepository extends JpaRepository<EscrowJpa, Long> {

    Optional<EscrowJpa> findByDeal_Id(Long dealId);
}
