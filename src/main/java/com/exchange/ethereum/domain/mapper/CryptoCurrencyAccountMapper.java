package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.domain.model.CryptoCurrencyAccount;
import com.exchange.ethereum.jpa.model.CryptoCurrencyAccountJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CryptoBalanceMapper.class})
public interface CryptoCurrencyAccountMapper {

    CryptoCurrencyAccountJpa accountToAccountJpa(CryptoCurrencyAccount cryptoCurrencyAccount);

    @Mapping(target = "balances", source = "cryptoBalances")
    CryptoCurrencyAccount accountJpaToAccount(CryptoCurrencyAccountJpa cryptoCurrencyAccountJpa);
}
