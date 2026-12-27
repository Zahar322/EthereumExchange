package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.OfferJpa;
import com.exchange.ethereum.jpa.model.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<OfferJpa, Long> {

    List<OfferJpa> findAllByAccount_Id(Long accountId);

    List<OfferJpa> findAllByCryptoCurrency_IdAndStatusOrderByCreatedAtAsc(Long cryptoCurrencyId, OfferStatus status);

    List<OfferJpa> findAllByCryptoCurrency_IdAndStatusAndAccount_IdNotOrderByCreatedAtAsc(Long cryptoCurrencyId,
                                                                                         OfferStatus status,
                                                                                         Long accountId);
}
