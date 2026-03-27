package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.CryptoBalanceApi;
import com.exchange.ethereum.domain.model.CryptoBalance;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.jpa.model.CryptoBalanceJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;

import static com.exchange.ethereum.utils.CurrencyUtils.calculateFiatAmount;
import static com.exchange.ethereum.utils.CurrencyUtils.convertToDecimalsAmount;
import static java.util.Optional.ofNullable;

@Mapper(componentModel = "spring")
public interface CryptoBalanceMapper {

    CryptoBalanceJpa cryptoBalanceToCryptoBalanceJpa(CryptoBalance cryptoBalance);

    CryptoBalance cryptoBalanceJpaToCryptoBalance(CryptoBalanceJpa cryptoBalanceJpa);

    @Mapping(target = "fiatCurrency", source = "cryptoBalance", qualifiedByName = "getFiatCurrency")
    @Mapping(target = "fiatBalance", source = "cryptoBalance", qualifiedByName = "getFiatBalance")
    @Mapping(target = "balance", source = "cryptoBalance", qualifiedByName = "getBalance")
    CryptoBalanceApi cryptoBalanceToCryptoBalanceApi(CryptoBalance cryptoBalance);

    @Named("getFiatCurrency")
    default String getFiatCurrency(CryptoBalance cryptoBalance) {
        return ofNullable(cryptoBalance.getCryptoCurrency())
                .map(CryptoCurrency::getCurrencyRate)
                .map(CurrencyRate::getTo)
                .orElse(null);
    }

    @Named("getFiatBalance")
    default BigDecimal getFiatBalance(CryptoBalance cryptoBalance) {
        return calculateFiatAmount(cryptoBalance.getBalance(), cryptoBalance.getCryptoCurrency());
    }

    @Named("getBalance")
    default BigDecimal getBalance(CryptoBalance cryptoBalance) {
        return convertToDecimalsAmount(cryptoBalance.getBalance(), cryptoBalance.getCryptoCurrency());
    }
}
