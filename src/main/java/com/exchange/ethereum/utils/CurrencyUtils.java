package com.exchange.ethereum.utils;

import com.exchange.ethereum.domain.model.CryptoCurrency;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CurrencyUtils {

    public static BigDecimal calculateFiatAmount(BigDecimal amount, CryptoCurrency cryptoCurrency) {
        if (cryptoCurrency.getCurrencyRate() == null) {
            return BigDecimal.ZERO;
        }
        return convertToDecimalsAmount(amount, cryptoCurrency)
                .multiply(cryptoCurrency.getCurrencyRate().getRate());
    }

    public static BigDecimal convertToDecimalsAmount(BigDecimal amount, CryptoCurrency cryptoCurrency) {
        Integer decimals = cryptoCurrency.getDecimals();
        return amount.divide(BigDecimal.TEN.pow(decimals), RoundingMode.UNNECESSARY);
    }
}
