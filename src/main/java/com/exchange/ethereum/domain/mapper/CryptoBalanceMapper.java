package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.domain.model.CryptoBalance;
import com.exchange.ethereum.jpa.model.CryptoBalanceJpa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CryptoBalanceMapper {

    CryptoBalanceJpa cryptoBalanceToCryptoBalanceJpa(CryptoBalance cryptoBalance);

    CryptoBalance cryptoBalanceJpaToCryptoBalance(CryptoBalanceJpa cryptoBalanceJpa);
}
