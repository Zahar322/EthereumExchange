package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.CryptoCurrencyRateMapper;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.jpa.model.CryptoCurrencyRateJpa;
import com.exchange.ethereum.jpa.repository.CryptoCurrencyRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyRateService {

    private final CryptoCurrencyRateMapper rateMapper;
    private final CryptoCurrencyRateRepository repository;

    public List<CurrencyRate> getCurrencyRates() {
        List<CryptoCurrencyRateJpa> currencyRates = findAllCryptoCurrencyRates();
        return rateMapper.cryptoCurrencyRatesToCurrencyRates(currencyRates);
    }

    public List<CryptoCurrencyRateJpa> findAllCryptoCurrencyRates() {
        return repository.findAll();
    }

    public void saveAll(List<CryptoCurrencyRateJpa> rates) {
        repository.saveAll(rates);
    }
}
