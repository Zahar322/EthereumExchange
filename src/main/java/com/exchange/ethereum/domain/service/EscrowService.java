package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.jpa.model.DealJpa;
import com.exchange.ethereum.jpa.model.EscrowJpa;
import com.exchange.ethereum.jpa.repository.EscrowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.exchange.ethereum.jpa.model.EscrowStatus.LOCKED;
import static com.exchange.ethereum.jpa.model.EscrowStatus.REFUNDED;
import static com.exchange.ethereum.jpa.model.EscrowStatus.RELEASED;

@Slf4j
@Service
@RequiredArgsConstructor
public class EscrowService {

    private final EscrowRepository escrowRepository;

    public EscrowJpa lock(DealJpa deal, BigDecimal amount) {
        EscrowJpa escrow = new EscrowJpa();
        escrow.setDeal(deal);
        escrow.setCryptoCurrency(deal.getCryptoCurrency());
        escrow.setAmount(amount);
        escrow.setStatus(LOCKED);
        escrow.setUpdatedAt(LocalDateTime.now());
        log.info("lock escrow amount {} {} for deal {}", amount, deal.getCryptoCurrency().getSymbol(), deal.getId());
        return escrowRepository.save(escrow);
    }

    public EscrowJpa release(DealJpa deal) {
        EscrowJpa escrow = getLockedEscrow(deal);
        escrow.setStatus(RELEASED);
        escrow.setUpdatedAt(LocalDateTime.now());
        log.info("release escrow for deal {}", deal.getId());
        return escrowRepository.save(escrow);
    }

    public EscrowJpa refund(DealJpa deal) {
        EscrowJpa escrow = getLockedEscrow(deal);
        escrow.setStatus(REFUNDED);
        escrow.setUpdatedAt(LocalDateTime.now());
        log.info("refund escrow for deal {}", deal.getId());
        return escrowRepository.save(escrow);
    }

    private EscrowJpa getLockedEscrow(DealJpa deal) {
        EscrowJpa escrow = escrowRepository.findByDeal_Id(deal.getId())
                .orElseThrow(() -> new IllegalStateException("Эскроу для сделки не найден"));
        if (escrow.getStatus() != LOCKED) {
            throw new IllegalStateException(String.format("Эскроу уже в статусе %s", escrow.getStatus()));
        }
        return escrow;
    }
}
