package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.CryptoNetworkApi;
import com.exchange.ethereum.domain.model.CryptoNetwork;
import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CryptoNetworkMapper {

    @Mapping(source = "cryptoCurrencies", target = "cryptoCurrencies", ignore = true)
    CryptoNetwork cryptoNetworkJpaToCryptoNetworkWithoutCurrency(CryptoNetworkJpa cryptoNetwork);

    CryptoNetworkApi cryptoNetworkToCryptoNetworkApi(CryptoNetwork cryptoNetwork);
}
