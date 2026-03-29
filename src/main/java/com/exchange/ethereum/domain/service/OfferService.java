package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.mapper.OfferMapper;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.jpa.model.OfferJpa;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferMapper offerMapper;
    private final UserService userService;
    private final OfferRepository offerRepository;

    @Transactional
    public void createOffer(Offer offer, Long telegramId) {
        UserJpa userJpa = userService.findByTelegramId(telegramId);
        createOffer(offer, userJpa);
    }

    public void createOffer(Offer offer, UserJpa user) {
        OfferJpa offerJpa = offerMapper.offerToOfferJpa(offer);
        offerJpa.setAccount(user.getAccount());
        offerRepository.save(offerJpa);
    }

    public List<OfferApi> findAllByAccountId(Long accountId) {
        return offerRepository.findAllByAccount_Id(accountId).stream()
                .map(offerMapper::offerJpaToOffer)
                .map(offerMapper::offerToOfferApi)
                .collect(Collectors.toList());
    }
}
