package com.exchange.ethereum.api.service;

import com.exchange.ethereum.api.model.OfferRequest;
import com.exchange.ethereum.domain.mapper.OfferMapper;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(value = "/offers", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class OfferServiceApi {

    private final OfferMapper offerMapper;
    private final OfferService offerService;

    @PostMapping
    public void createOffer(@RequestBody OfferRequest offerRequest) {
        Offer offer = offerMapper.offerApiToOffer(offerRequest.getOffer());
        offerService.createOffer(offer, offerRequest.getTelegramId());
    }
}
