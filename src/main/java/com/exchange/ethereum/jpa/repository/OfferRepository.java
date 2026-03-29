package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.OfferJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<OfferJpa, Long> {

    List<OfferJpa> findAllByAccount_Id(Long accountId);
}
