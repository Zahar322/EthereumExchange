package com.exchange.ethereum.api.service;

import com.exchange.ethereum.api.model.UserApi;
import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.CryptoCurrencyPair;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.service.EthereumService;
import com.exchange.ethereum.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(value = "/users", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UserServiceApi {

    private final UserMapper userMapper;
    private final UserService userService;
    private final EthereumService ethereumService;

    @GetMapping("/{telegramId}")
    public UserApi getUser(@PathVariable Long telegramId) {
        User user = userService.findUserByTelegramId(telegramId).orElse(null);
        return userMapper.userToUserApi(user);
    }

    @PostMapping
    public void generateUser(@RequestParam Long telegramId) {
        userService.generateUser(telegramId);
    }

    @PostMapping("/transfer")
    public void transferERC20(@RequestParam BigInteger amount,
                              @RequestParam String tokenAddress,
                              @RequestParam String from,
                              @RequestParam String to) throws Exception {
        ethereumService.transferERC20Token(amount, tokenAddress, from, to);
    }

    @GetMapping("/price/{from}")
    public List<CryptoCurrencyPair> getPrice(@PathVariable String from) throws Exception {
        return ethereumService.getPairs(from);
    }
}
