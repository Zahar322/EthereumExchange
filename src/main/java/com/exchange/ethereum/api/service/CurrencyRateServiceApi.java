package com.exchange.ethereum.api.service;

import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(value = "/currency-rates", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class CurrencyRateServiceApi {

    private final CurrencyRateService currencyRateService;

    @GetMapping
    public List<CurrencyRate> getUserCurrencyRates() {
        return currencyRateService.getCurrencyRates();
    }
}
