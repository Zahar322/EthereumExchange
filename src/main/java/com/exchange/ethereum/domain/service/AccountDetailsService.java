package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.AccountDetailMapper;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.jpa.model.AccountDetailJpa;
import com.exchange.ethereum.jpa.model.UserJpa;
import com.exchange.ethereum.jpa.repository.AccountDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountDetailsService {

    private final UserService userService;
    private final AccountDetailMapper accountDetailMapper;
    private final AccountDetailRepository accountDetailRepository;

    @Transactional
    public void addAccountDetail(AccountDetail accountDetail, int telegramId) {
        UserJpa userJpa = userService.findByTelegramId((long) telegramId);
        addAccountDetail(accountDetail, userJpa);
    }

    public void addAccountDetail(AccountDetail accountDetail, UserJpa userJpa) {
        AccountDetailJpa accountDetailJpa = accountDetailMapper.accountDetailToAccountDetailsJpa(accountDetail);
        accountDetailJpa.setAccount(userJpa.getAccount());
        accountDetailRepository.save(accountDetailJpa);
    }
}
