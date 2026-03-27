package com.exchange.ethereum.api.service;

import com.exchange.ethereum.api.model.AccountDetailRequest;
import com.exchange.ethereum.domain.mapper.AccountDetailMapper;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.service.AccountDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(value = "/account-details", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class AccountDetailsServiceApi {

    private final AccountDetailMapper accountDetailMapper;
    private final AccountDetailsService accountDetailsService;

    @PostMapping
    public void addAccountDetails(@RequestBody AccountDetailRequest request) {
        AccountDetail accountDetail = accountDetailMapper.accountDetailApiToAccountDetails(request.getAccountDetail());
        accountDetailsService.addAccountDetail(accountDetail, request.getTelegramId());
    }
}
