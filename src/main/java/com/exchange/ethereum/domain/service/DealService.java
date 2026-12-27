package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.mapper.OfferMapper;
import com.exchange.ethereum.jpa.model.BankAccountJpa;
import com.exchange.ethereum.jpa.model.CreditCardJpa;
import com.exchange.ethereum.jpa.model.DealJpa;
import com.exchange.ethereum.jpa.model.EscrowJpa;
import com.exchange.ethereum.jpa.model.OfferJpa;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.DealRepository;
import com.exchange.ethereum.jpa.repository.EscrowRepository;
import com.exchange.ethereum.jpa.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.jpa.model.DealStatus.AWAITING_PAYMENT;
import static com.exchange.ethereum.jpa.model.DealStatus.CANCELLED;
import static com.exchange.ethereum.jpa.model.DealStatus.COMPLETED;
import static com.exchange.ethereum.jpa.model.DealStatus.PAID;
import static com.exchange.ethereum.jpa.model.OfferStatus.ACTIVE;
import static com.exchange.ethereum.utils.RateUtils.calculateOfferPrice;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    public static final String ROLE_BUYER = "BUYER";
    public static final String ROLE_SELLER = "SELLER";

    private final DealRepository dealRepository;
    private final EscrowRepository escrowRepository;
    private final OfferRepository offerRepository;
    private final OfferMapper offerMapper;
    private final UserService userService;
    private final CurrencyRateService currencyRateService;
    private final EscrowService escrowService;

    @Transactional(readOnly = true)
    public BigDecimal resolveUnitPrice(Offer offer) {
        CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(offer.getCryptoCurrency().getId());
        return calculateOfferPrice(currencyRate, offer);
    }

    public void validateFiatAmount(Offer offer, BigDecimal fiatAmount) {
        if (fiatAmount == null || fiatAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительным числом");
        }
        if (offer.getMinLimit() != null && fiatAmount.compareTo(offer.getMinLimit()) < 0) {
            throw new IllegalArgumentException(String.format("Минимальная сумма сделки %s$", offer.getMinLimit().stripTrailingZeros().toPlainString()));
        }
        if (offer.getMaxLimit() != null && fiatAmount.compareTo(offer.getMaxLimit()) > 0) {
            throw new IllegalArgumentException(String.format("Максимальная сумма сделки %s$", offer.getMaxLimit().stripTrailingZeros().toPlainString()));
        }
    }

    public BigDecimal calculateCryptoAmount(Offer offer, BigDecimal fiatAmount, BigDecimal unitPrice) {
        validateFiatAmount(offer, fiatAmount);
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Некорректная цена объявления");
        }
        return fiatAmount.divide(unitPrice, 8, RoundingMode.HALF_UP);
    }

    @Transactional
    public Deal createDeal(Long offerId, Long buyerTelegramId, BigDecimal fiatAmount) {
        UserJpa buyer = userService.findByTelegramId(buyerTelegramId);
        OfferJpa offerJpa = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalStateException("Объявление не найдено"));
        if (offerJpa.getStatus() != ACTIVE) {
            throw new IllegalStateException("Объявление уже отменено");
        }
        if (offerJpa.getAccount() == null || offerJpa.getAccount().getId().equals(buyer.getAccount().getId())) {
            throw new IllegalStateException("Нельзя купить собственное объявление");
        }
        Offer offer = offerMapper.offerJpaToOffer(offerJpa);
        BigDecimal unitPrice = calculateOfferPrice(
                currencyRateService.findByCryptoCurrencyId(offer.getCryptoCurrency().getId()), offer);
        BigDecimal cryptoAmount = calculateCryptoAmount(offer, fiatAmount, unitPrice);

        DealJpa deal = new DealJpa();
        deal.setOffer(offerJpa);
        deal.setBuyerAccount(buyer.getAccount());
        deal.setSellerAccount(offerJpa.getAccount());
        deal.setCryptoCurrency(offerJpa.getCryptoCurrency());
        deal.setPrice(unitPrice);
        deal.setFiatAmount(fiatAmount);
        deal.setCryptoAmount(cryptoAmount);
        deal.setStatus(AWAITING_PAYMENT);
        deal.setUpdatedAt(LocalDateTime.now());
        deal = dealRepository.save(deal);

        EscrowJpa escrow = escrowService.lock(deal, cryptoAmount);
        log.info("deal {} created for offer {}, buyer {}, seller {}", deal.getId(), offerId,
                buyer.getTelegramId(), offerJpa.getAccount().getId());
        return mapDeal(deal, escrow, buyer.getAccount().getId());
    }

    @Transactional
    public Deal markPaid(Long dealId, Long telegramId) {
        UserJpa user = userService.findByTelegramId(telegramId);
        DealJpa deal = getDeal(dealId);
        Long accountId = user.getAccount().getId();
        requireParticipant(deal, accountId);
        if (!deal.getBuyerAccount().getId().equals(accountId)) {
            throw new IllegalStateException("Отметить оплату может только покупатель");
        }
        if (deal.getStatus() != AWAITING_PAYMENT) {
            throw new IllegalStateException(String.format("Нельзя отметить оплату для сделки в статусе %s", deal.getStatus()));
        }
        deal.setStatus(PAID);
        deal.setUpdatedAt(LocalDateTime.now());
        dealRepository.save(deal);
        return mapDeal(deal, getEscrow(deal), accountId);
    }

    @Transactional
    public Deal releaseEscrow(Long dealId, Long telegramId) {
        UserJpa user = userService.findByTelegramId(telegramId);
        DealJpa deal = getDeal(dealId);
        Long accountId = user.getAccount().getId();
        requireParticipant(deal, accountId);
        if (!deal.getSellerAccount().getId().equals(accountId)) {
            throw new IllegalStateException("Подтвердить получение оплаты может только продавец");
        }
        if (deal.getStatus() != PAID) {
            throw new IllegalStateException("Сделка ещё не оплачена покупателем");
        }
        EscrowJpa escrow = escrowService.release(deal);
        deal.setStatus(COMPLETED);
        deal.setUpdatedAt(LocalDateTime.now());
        dealRepository.save(deal);
        return mapDeal(deal, escrow, accountId);
    }

    @Transactional
    public Deal cancelDeal(Long dealId, Long telegramId) {
        UserJpa user = userService.findByTelegramId(telegramId);
        DealJpa deal = getDeal(dealId);
        Long accountId = user.getAccount().getId();
        requireParticipant(deal, accountId);
        if (deal.getStatus() == COMPLETED || deal.getStatus() == CANCELLED) {
            throw new IllegalStateException(String.format("Сделка уже в статусе %s", deal.getStatus()));
        }
        boolean isBuyer = deal.getBuyerAccount().getId().equals(accountId);
        if (isBuyer && deal.getStatus() == PAID) {
            throw new IllegalStateException("После отметки об оплате отменить сделку может только продавец");
        }
        EscrowJpa escrow = escrowService.refund(deal);
        deal.setStatus(CANCELLED);
        deal.setUpdatedAt(LocalDateTime.now());
        dealRepository.save(deal);
        return mapDeal(deal, escrow, accountId);
    }

    @Transactional(readOnly = true)
    public Deal getDealForUser(Long dealId, Long telegramId) {
        UserJpa user = userService.findByTelegramId(telegramId);
        DealJpa deal = getDeal(dealId);
        Long accountId = user.getAccount().getId();
        requireParticipant(deal, accountId);
        return mapDeal(deal, getEscrow(deal), accountId);
    }

    @Transactional(readOnly = true)
    public List<DealApi> findActiveDeals(Long accountId) {
        return dealRepository.findAllForAccountAndStatusIn(accountId, EnumSet.of(AWAITING_PAYMENT, PAID)).stream()
                .map(deal -> toApi(mapDeal(deal, getEscrow(deal), accountId)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Deal> findAllForAccount(Long accountId) {
        return dealRepository.findAllForAccount(accountId).stream()
                .map(deal -> mapDeal(deal, getEscrow(deal), accountId))
                .collect(Collectors.toList());
    }

    public DealApi toApi(Deal deal) {
        DealApi api = new DealApi();
        api.setId(deal.getId());
        api.setOfferId(deal.getOfferId());
        api.setCryptoCurrencySymbol(deal.getCryptoCurrency() != null ? deal.getCryptoCurrency().getSymbol() : null);
        api.setPrice(deal.getPrice());
        api.setCryptoAmount(deal.getCryptoAmount());
        api.setFiatAmount(deal.getFiatAmount());
        api.setStatus(deal.getStatus());
        api.setEscrowStatus(deal.getEscrowStatus());
        api.setPaymentDetails(deal.getPaymentDetails());
        api.setRole(deal.getRole());
        api.setCreatedAt(deal.getCreatedAt());
        return api;
    }

    private Deal mapDeal(DealJpa deal, EscrowJpa escrow, Long accountId) {
        Deal domain = new Deal();
        domain.setId(deal.getId());
        domain.setOfferId(deal.getOffer() != null ? deal.getOffer().getId() : null);
        domain.setBuyerAccountId(deal.getBuyerAccount() != null ? deal.getBuyerAccount().getId() : null);
        domain.setSellerAccountId(deal.getSellerAccount() != null ? deal.getSellerAccount().getId() : null);
        if (deal.getCryptoCurrency() != null) {
            com.exchange.ethereum.domain.model.CryptoCurrency currency = new com.exchange.ethereum.domain.model.CryptoCurrency();
            currency.setId(deal.getCryptoCurrency().getId());
            currency.setSymbol(deal.getCryptoCurrency().getSymbol());
            currency.setAddress(deal.getCryptoCurrency().getAddress());
            currency.setDecimals(deal.getCryptoCurrency().getDecimals());
            domain.setCryptoCurrency(currency);
        }
        domain.setPrice(deal.getPrice());
        domain.setCryptoAmount(deal.getCryptoAmount());
        domain.setFiatAmount(deal.getFiatAmount());
        domain.setStatus(deal.getStatus());
        domain.setEscrowStatus(escrow != null ? escrow.getStatus() : null);
        domain.setPaymentDetails(paymentDetails(deal.getOffer()));
        domain.setCreatedAt(deal.getCreatedAt());
        domain.setUpdatedAt(deal.getUpdatedAt());
        boolean isBuyer = accountId != null && accountId.equals(domain.getBuyerAccountId());
        domain.setRole(accountId == null ? null : (isBuyer ? ROLE_BUYER : ROLE_SELLER));
        return domain;
    }

    private String paymentDetails(OfferJpa offer) {
        if (offer == null || offer.getAccountDetail() == null) {
            return "не указан";
        }
        if (offer.getAccountDetail() instanceof BankAccountJpa) {
            BankAccountJpa bankAccount = (BankAccountJpa) offer.getAccountDetail();
            return String.format("%s, счет %s", bankAccount.getBankName(), bankAccount.getBankAccount());
        }
        if (offer.getAccountDetail() instanceof CreditCardJpa) {
            CreditCardJpa creditCard = (CreditCardJpa) offer.getAccountDetail();
            return String.format("%s, карта %s", creditCard.getBankName(), creditCard.getCardNumber());
        }
        return offer.getAccountDetail().getBankName();
    }

    private DealJpa getDeal(Long dealId) {
        return dealRepository.findById(dealId)
                .orElseThrow(() -> new IllegalStateException("Сделка не найдена"));
    }

    private EscrowJpa getEscrow(DealJpa deal) {
        return escrowRepository.findByDeal_Id(deal.getId()).orElse(null);
    }

    private void requireParticipant(DealJpa deal, Long accountId) {
        boolean participant = (deal.getBuyerAccount() != null && deal.getBuyerAccount().getId().equals(accountId))
                || (deal.getSellerAccount() != null && deal.getSellerAccount().getId().equals(accountId));
        if (!participant) {
            throw new IllegalStateException("Вы не участник этой сделки");
        }
    }
}
