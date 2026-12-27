package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.mapper.OfferMapper;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.jpa.model.OfferJpa;
import com.exchange.ethereum.jpa.model.OfferStatus;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.jpa.model.OfferStatus.ACTIVE;
import static com.exchange.ethereum.jpa.model.OfferStatus.CANCELLED;
import static com.exchange.ethereum.utils.RateUtils.calculateOfferPrice;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferMapper offerMapper;
    private final UserService userService;
    private final CurrencyRateService currencyRateService;
    private final OfferRepository offerRepository;

    @Transactional
    public void createOffer(Offer offer, Long telegramId) {
        UserJpa userJpa = userService.findByTelegramId(telegramId);
        createOffer(offer, userJpa);
    }

    public void createOffer(Offer offer, UserJpa user) {
        OfferJpa offerJpa = offerMapper.offerToOfferJpa(offer);
        offerJpa.setAccount(user.getAccount());
        offerJpa.setStatus(ACTIVE);
        offerRepository.save(offerJpa);
        offer.setId(offerJpa.getId());
        offer.setStatus(ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<OfferApi> findAllByAccountId(Long accountId) {
        return offerRepository.findAllByAccount_Id(accountId).stream()
                .map(offerMapper::offerJpaToOffer)
                .map(this::enrichAndMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OfferApi> findActiveByCurrency(Long cryptoCurrencyId, Long excludeAccountId) {
        return offerRepository.findAllByCryptoCurrency_IdAndStatusAndAccount_IdNotOrderByCreatedAtAsc(
                        cryptoCurrencyId, ACTIVE, excludeAccountId).stream()
                .map(offerMapper::offerJpaToOffer)
                .map(this::enrichAndMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Offer findForBuy(Long offerId, Long buyerAccountId) {
        OfferJpa offerJpa = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalStateException("Объявление не найдено"));
        if (offerJpa.getStatus() != ACTIVE) {
            throw new IllegalStateException("Объявление уже отменено");
        }
        if (offerJpa.getAccount() != null && offerJpa.getAccount().getId().equals(buyerAccountId)) {
            throw new IllegalStateException("Нельзя купить собственное объявление");
        }
        return offerMapper.offerJpaToOffer(offerJpa);
    }

    @Transactional(readOnly = true)
    public Offer findById(Long offerId) {
        return offerRepository.findById(offerId)
                .map(offerMapper::offerJpaToOffer)
                .orElseThrow(() -> new IllegalStateException("Объявление не найдено"));
    }

    @Transactional
    public Offer cancelOffer(Long offerId, Long telegramId) {
        UserJpa userJpa = userService.findByTelegramId(telegramId);
        OfferJpa offerJpa = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalStateException("Объявление не найдено"));
        if (offerJpa.getAccount() == null || !offerJpa.getAccount().getId().equals(userJpa.getAccount().getId())) {
            throw new IllegalStateException("Нельзя отменить чужое объявление");
        }
        if (offerJpa.getStatus() == CANCELLED) {
            throw new IllegalStateException("Объявление уже отменено");
        }
        offerJpa.setStatus(CANCELLED);
        offerJpa.setUpdatedAt(java.time.LocalDateTime.now());
        offerRepository.save(offerJpa);
        return offerMapper.offerJpaToOffer(offerJpa);
    }

    private OfferApi enrichAndMap(Offer offer) {
        OfferApi offerApi = offerMapper.offerToOfferApi(offer);
        if (offer.getStatus() == null) {
            offerApi.setStatus(OfferStatus.ACTIVE);
        }
        if (offer.getCryptoCurrency() != null && offer.getCryptoCurrency().getId() != null) {
            try {
                CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(offer.getCryptoCurrency().getId());
                BigDecimal calculatedPrice = calculateOfferPrice(currencyRate, offer);
                offerApi.setCalculatedPrice(calculatedPrice);
            } catch (Exception ignored) {
                offerApi.setCalculatedPrice(offer.getPrice());
            }
        }
        return offerApi;
    }
}
