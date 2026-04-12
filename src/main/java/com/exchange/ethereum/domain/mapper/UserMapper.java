package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.UserApi;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.jpa.model.UserJpa;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {AccountMapper.class, CryptoBalanceMapper.class, AccountDetailMapper.class})
public interface UserMapper {

    User userJpaToUser(UserJpa user);

    UserApi userToUserApi(User user);
}
