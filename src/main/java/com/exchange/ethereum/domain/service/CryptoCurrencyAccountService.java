package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.mapper.CryptoCurrencyAccountMapper;
import com.exchange.ethereum.domain.model.CryptoCurrencyAccount;
import com.exchange.ethereum.exception.CryptoAccountNotFoundException;
import com.exchange.ethereum.exception.GenerateAccountException;
import com.exchange.ethereum.jpa.model.CryptoBalanceJpa;
import com.exchange.ethereum.jpa.model.CryptoCurrencyAccountJpa;
import com.exchange.ethereum.jpa.model.CryptoCurrencyJpa;
import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import com.exchange.ethereum.jpa.repository.CryptoCurrencyAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Wallet;
import org.web3j.crypto.WalletFile;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoCurrencyAccountService {

    private final CryptoNetworkService cryptoNetworkService;
    private final CryptoCurrencyAccountMapper cryptoCurrencyAccountMapper;
    private final CryptoCurrencyAccountRepository cryptoCurrencyAccountRepository;

    @Transactional
    public CryptoCurrencyAccount findByAddress(String address) {
        return cryptoCurrencyAccountRepository.findByAddress(address)
                .map(cryptoCurrencyAccountMapper::accountJpaToAccount)
                .orElseThrow(CryptoAccountNotFoundException::new);
    }

    public Set<CryptoCurrencyAccountJpa> generateJpaAccounts() {
        return cryptoNetworkService.findAll().stream()
                .map(this::generateAccountJpa)
                .collect(Collectors.toSet());
    }

    public CryptoCurrencyAccountJpa generateAccountJpa(CryptoNetworkJpa cryptoNetwork) {
        CryptoCurrencyAccount account = generateAccount();
        CryptoCurrencyAccountJpa accountJpa = cryptoCurrencyAccountMapper.accountToAccountJpa(account);
        accountJpa.setCryptoNetwork(cryptoNetwork);
        accountJpa.setCryptoBalances(generateCryptoBalances(cryptoNetwork));
        return accountJpa;
    }

    private Set<CryptoBalanceJpa> generateCryptoBalances(CryptoNetworkJpa cryptoNetwork) {
        return cryptoNetwork.getCryptoCurrencies().stream()
                .map(this::generateCryptoBalance)
                .collect(Collectors.toSet());
    }

    private CryptoBalanceJpa generateCryptoBalance(CryptoCurrencyJpa cryptoCurrencyJpa) {
        CryptoBalanceJpa balance = new CryptoBalanceJpa();
        balance.setCryptoCurrency(cryptoCurrencyJpa);
        balance.setBalance(BigDecimal.ZERO);
        return balance;
    }

    public CryptoCurrencyAccount generateAccount() {
        try {
            ECKeyPair ecKeyPair = Keys.createEcKeyPair();
            BigInteger privateKeyInDec = ecKeyPair.getPrivateKey();
            String sPrivatekeyInHex = privateKeyInDec.toString(16);
            String password = UUID.randomUUID().toString();
            WalletFile aWallet = Wallet.createLight(password, ecKeyPair);
            String sAddress = "0x" + aWallet.getAddress();
            return CryptoCurrencyAccount.builder()
                    .address(sAddress)
                    .password(password)
                    .privateKey(sPrivatekeyInHex)
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error. Failed generate account ", e);
            throw new GenerateAccountException();
        }
    }
}
