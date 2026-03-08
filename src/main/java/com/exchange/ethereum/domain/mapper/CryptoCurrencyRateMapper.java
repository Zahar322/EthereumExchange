package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.jpa.model.CryptoCurrencyRateJpa;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CryptoCurrencyRateMapper {

    CurrencyRate cryptoCurrencyRateToCurrencyRate(CryptoCurrencyRateJpa cryptoCurrencyJpa);

    List<CurrencyRate> cryptoCurrencyRatesToCurrencyRates(List<CryptoCurrencyRateJpa> cryptoCurrencies);
}
