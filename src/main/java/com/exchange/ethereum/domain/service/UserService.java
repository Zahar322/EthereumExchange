package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final AccountService accountService;
    private final UserRepository userRepository;
    private final CurrencyRateService currencyRateService;

    @Transactional
    public void generateUser(Long telegramId) {
        UserJpa userJpa = new UserJpa();
        userJpa.setTelegramId(telegramId);
        userJpa.setAccount(accountService.generateAccountJpa());
        userRepository.save(userJpa);
    }

    @Transactional
    public User findByTelegramId(Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .map(this::getUserWithBalance)
                .orElseThrow(() -> new RuntimeException());
    }

    private User getUserWithBalance(UserJpa userJpa) {
        User user = userMapper.userJpaToUser(userJpa);
        currencyRateService.getCurrencyRates();
//        accountService.setAccountBalance(user.getAccount());
        return user;
    }
}
