package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.model.Account;
import com.exchange.ethereum.jpa.model.AccountJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final EthereumService ethereumService;
    private final CryptoCurrencyAccountService accountService;

    public AccountJpa generateAccountJpa() {
        AccountJpa accountJpa = new AccountJpa();
        accountJpa.setCryptoCurrencyAccounts(accountService.generateJpaAccounts());
        return accountJpa;
    }

    public void setAccountBalance(Account account) {
        ethereumService.setERC20TokenBalance(account);
    }
}
