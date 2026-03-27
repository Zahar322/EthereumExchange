package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.OfferJpa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<OfferJpa, Long> {
}
