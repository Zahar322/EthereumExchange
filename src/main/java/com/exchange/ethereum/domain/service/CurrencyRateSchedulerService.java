package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.contracts.AggregatorV3Interface;
import com.exchange.ethereum.domain.model.CryptoCurrencyAccount;
import com.exchange.ethereum.jpa.model.CryptoCurrencyRateJpa;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.DefaultGasProvider;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static java.util.Optional.ofNullable;

@Slf4j
@Service
public class CurrencyRateSchedulerService {

    private final Map<String, Web3j> web3Clients;
    private final CurrencyRateService currencyRateService;
    private final CryptoCurrencyAccountService cryptoCurrencyAccountService;

    public CurrencyRateSchedulerService(@Qualifier("web3Clients") Map<String, Web3j> web3Clients,
                                        CurrencyRateService currencyRateService,
                                        CryptoCurrencyAccountService cryptoCurrencyAccountService) {
        this.web3Clients = web3Clients;
        this.currencyRateService = currencyRateService;
        this.cryptoCurrencyAccountService = cryptoCurrencyAccountService;
    }

    @Scheduled(fixedRateString = "${scheduler.currency-rate.period}")
    public void updateCurrencyRate() {
        CryptoCurrencyAccount currencyAccount = cryptoCurrencyAccountService.generateAccount();
        Credentials credentials = Credentials.create(currencyAccount.getPrivateKey());
        List<CryptoCurrencyRateJpa> currencyRates = currencyRateService.findAllCryptoCurrencyRates();
        for (CryptoCurrencyRateJpa currencyRate : currencyRates) {
            BigDecimal rate = getCryptoCurrencyRate(currencyRate, credentials);
            log.info("get currency rate {} - {}, rate {}", currencyRate.getFrom(), currencyRate.getTo(), rate);
            ofNullable(rate).ifPresent(currencyRate::setRate);
            currencyRate.setUpdatedAt(LocalDateTime.now());
        }
        currencyRateService.saveAll(currencyRates);
    }

    private BigDecimal getCryptoCurrencyRate(CryptoCurrencyRateJpa currencyRate, Credentials credentials) {
        try {
            Web3j web3j = web3Clients.get(currencyRate.getCryptoCurrency().getCryptoNetwork().getName());
            AggregatorV3Interface token = AggregatorV3Interface.load(currencyRate.getAddress(), web3j, credentials, new DefaultGasProvider());
            BigInteger price = token.latestRoundData().send().component2();
            BigInteger decimals = token.decimals().send();
            return new BigDecimal(price).divide(BigDecimal.TEN.pow(decimals.intValue()));
        } catch (Exception e) {
            log.error("Unexpected error. Failed get currency rate {} - {}", currencyRate.getFrom(), currencyRate.getTo());
            return null;
        }
    }

}
