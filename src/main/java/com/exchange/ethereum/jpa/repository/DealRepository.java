package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.DealJpa;
import com.exchange.ethereum.jpa.model.DealStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DealRepository extends JpaRepository<DealJpa, Long> {

    @Query("select d from DealJpa d where d.buyerAccount.id = :accountId or d.sellerAccount.id = :accountId order by d.createdAt desc")
    List<DealJpa> findAllForAccount(@Param("accountId") Long accountId);

    @Query("select d from DealJpa d where (d.buyerAccount.id = :accountId or d.sellerAccount.id = :accountId) and d.status in :statuses order by d.createdAt desc")
    List<DealJpa> findAllForAccountAndStatusIn(@Param("accountId") Long accountId,
                                               @Param("statuses") Collection<DealStatus> statuses);

    boolean existsByOffer_IdAndStatusIn(Long offerId, Collection<DealStatus> statuses);
}
