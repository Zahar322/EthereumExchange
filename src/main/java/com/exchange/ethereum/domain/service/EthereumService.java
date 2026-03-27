package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.contracts.ERC20;
import com.exchange.ethereum.domain.model.Account;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.domain.model.CryptoCurrencyAccount;
import com.exchange.ethereum.domain.model.CryptoCurrencyPair;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.DefaultGasProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;

@Slf4j
@Service
@RequiredArgsConstructor
public class EthereumService {

    private final Web3j web3j;
    private final CryptoCurrencyAccountService currencyAccountService;
    private static final int TOKEN0_DECIMALS = 6;  // USDC
    private static final int TOKEN1_DECIMALS = 18; // ETH


    public void transferERC20Token(BigInteger amount,
                                   String tokenAddress,
                                   String from,
                                   String to) throws Exception {
        CryptoCurrencyAccount account = currencyAccountService.findByAddress(from);
        Credentials credentials = Credentials.create(account.getPrivateKey());
        ERC20 token = ERC20.load(tokenAddress, web3j, credentials, new DefaultGasProvider());
        TransactionReceipt transactionReceipt = token.transfer(to, amount).send();
        log.info("successful transaction, hash {}", transactionReceipt.getTransactionHash());
    }

    public void setERC20TokenBalance(Account account) {
        CryptoCurrencyAccount ethereumAccount = account.getEthereunAccount();
        if (ethereumAccount != null) {
            setERC20TokenBalance(ethereumAccount);
        }
    }

    private void setERC20TokenBalance(CryptoCurrencyAccount ethereunAccount) {
        Credentials credentials = Credentials.create(ethereunAccount.getPrivateKey());
        for (CryptoCurrency cryptoCurrency : ethereunAccount.getCryptoNetwork().getCryptoCurrencies()) {
            setERC20TokenBalance(cryptoCurrency, credentials, ethereunAccount.getAddress());
        }
    }

    private void setERC20TokenBalance(CryptoCurrency cryptoCurrency, Credentials credentials, String address) {
        try {
            ERC20 token = ERC20.load(cryptoCurrency.getAddress(), web3j, credentials, new DefaultGasProvider());
            BigInteger balanceOf = token.balanceOf(address).send();
            BigInteger decimals = token.decimals().send();
            BigDecimal balance = new BigDecimal(balanceOf).divide(BigDecimal.TEN.pow(decimals.intValue()));
//            cryptoCurrency.setBalance(balance);
        } catch (Exception e) {
            log.error("Unexpected error. Failed get balance {} ", address, e);
        }
    }

    public List<CryptoCurrencyPair> getPairs(String from) throws Exception {
        BigDecimal usdcUni = getEthToUSDCValue(from);
        BigDecimal usdcSushi = getSushiSwapV2Price();
        return asList(new CryptoCurrencyPair("UniV3", "USDC", "WETH", usdcUni), new CryptoCurrencyPair("Sushi", "USDC", "WETH", usdcSushi));
    }

    private BigDecimal getEthToUSDCValue(String from) throws IOException {
        String poolAddress = "0x8ad599c3A0ff1De082011EFDDc58f1908eb6e6D8";
        Function function = new Function(
                "slot0",
                Collections.emptyList(),
                asList(
                        new TypeReference<Uint256>() {}, // sqrtPriceX96
                        new TypeReference<Uint256>() {} // tick
                )
        );
        String encodedFunction = org.web3j.abi.FunctionEncoder.encode(function);
        String response = web3j.ethCall(
                org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                        null, // from
                        poolAddress,
                        encodedFunction
                ),
                DefaultBlockParameterName.LATEST
        ).send().getValue();
        List<Type> decoded = FunctionReturnDecoder.decode(response, function.getOutputParameters());
        BigInteger value = ((Uint256) decoded.get(0)).getValue();
        return calculateEthPrice(value, TOKEN0_DECIMALS, TOKEN1_DECIMALS);
    }

    private double calculatePriceFromSqrtX96(BigInteger sqrtPriceX96, int token0Decimals, int token1Decimals) {
        double sqrtPrice = sqrtPriceX96.doubleValue() / Math.pow(2, 96);
        return Math.pow(sqrtPrice, 2) * Math.pow(10, token1Decimals - token0Decimals);
    }

    private BigDecimal calculateEthPrice(BigInteger sqrtPriceX96, int token0Decimals, int token1Decimals) {
        // 1. Конвертируем sqrtPriceX96 в цену token1 относительно token0
        BigDecimal sqrtPrice = new BigDecimal(sqrtPriceX96)
                .divide(BigDecimal.valueOf(2).pow(96), 18, RoundingMode.HALF_UP);

        BigDecimal price = sqrtPrice.pow(2);

        // 2. Корректируем с учетом decimals:
        // price = (amount1 / amount0) * (10^token0Decimals / 10^token1Decimals)
        int decimalsDiff = token0Decimals - token1Decimals; // Для ETH/USDC: 6 - 18 = -12
        BigDecimal decimalsFactor;

        if (decimalsDiff > 0) {
            decimalsFactor = BigDecimal.TEN.pow(decimalsDiff);
        } else {
            decimalsFactor = BigDecimal.ONE.divide(
                    BigDecimal.TEN.pow(-decimalsDiff),
                    18,
                    RoundingMode.HALF_UP
            );
        }
        BigDecimal multiply = price.multiply(decimalsFactor);

        return BigDecimal.ONE.divide(multiply, multiply.scale(), RoundingMode.HALF_UP);
    }

    private BigDecimal getSushiSwapV2Price() throws Exception {
        // Читаем резервы через getReserves()
        String poolAddress = "0x397FF1542f962076d0BFE58eA045FfA2d347ACa0";
        Function function = new Function(
                "getReserves",
                Collections.emptyList(),
                asList(
                        new TypeReference<Uint256>() {}, // reserve0
                        new TypeReference<Uint256>() {}, // reserve1
                        new TypeReference<Uint256>() {}  // timestamp
                )
        );

        String response = web3j.ethCall(
                org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                        null,
                        poolAddress,
                        org.web3j.abi.FunctionEncoder.encode(function)
                ),
                DefaultBlockParameterName.LATEST
        ).send().getValue();

        List<Type> reserves = FunctionReturnDecoder.decode(response, function.getOutputParameters());
        BigInteger reserve0 = ((Uint256) reserves.get(0)).getValue(); // USDC
        BigInteger reserve1 = ((Uint256) reserves.get(1)).getValue(); // ETH

        // Цена = (reserve0 / reserve1) * 10^(decimals1 - decimals0)
        return new BigDecimal(reserve0)
                .divide(new BigDecimal(reserve1), 18, RoundingMode.HALF_UP)
                .multiply(BigDecimal.TEN.pow(TOKEN1_DECIMALS - TOKEN0_DECIMALS));
    }
}
