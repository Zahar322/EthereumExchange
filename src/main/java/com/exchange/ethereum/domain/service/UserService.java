package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final AccountService accountService;
    private final UserRepository userRepository;
    private final CurrencyRateService currencyRateService;

    @Transactional
    public User generateUser(Long telegramId) {
        UserJpa userJpa = new UserJpa();
        userJpa.setTelegramId(telegramId);
        userJpa.setAccount(accountService.generateAccountJpa());
        return userMapper.userJpaToUser(userRepository.save(userJpa));
    }

    @Transactional
    public Optional<User> findUserByTelegramId(Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .map(userMapper::userJpaToUser);
    }

    @Transactional
    public UserJpa findByTelegramId(Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .orElseThrow(RuntimeException::new);
    }
}
