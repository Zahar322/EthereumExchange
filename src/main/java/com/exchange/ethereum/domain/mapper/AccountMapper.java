package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.domain.model.Account;
import com.exchange.ethereum.jpa.model.AccountJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CryptoCurrencyAccountMapper.class, AccountDetailMapper.class})
public interface AccountMapper {

    @Mapping(target = "cryptoAccounts", source = "cryptoCurrencyAccounts")
    Account accountJpaToAccount(AccountJpa account);
}
