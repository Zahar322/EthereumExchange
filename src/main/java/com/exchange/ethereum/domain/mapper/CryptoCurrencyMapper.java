package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.CryptoCurrencyApi;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.jpa.model.CryptoCurrencyJpa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CryptoCurrencyMapper {

    CryptoCurrency cryptoCurrencyJpaToCryptoCurrency(CryptoCurrencyJpa cryptoCurrency);

    CryptoCurrencyApi cryptoCurrencyToCryptoCurrencyApi(CryptoCurrency cryptoCurrency);
}
