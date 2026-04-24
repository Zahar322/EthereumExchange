package com.exchange.ethereum.utils;

import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Offer;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.exchange.ethereum.jpa.model.OfferType.FIX;
import static com.exchange.ethereum.jpa.model.OfferType.MONEY;
import static com.exchange.ethereum.utils.Constants.HUNDRED;

public class RateUtils {

    public static BigDecimal calculateOfferPrice(CurrencyRate currencyRate,
                                                 Offer offer) {
        if (offer.getType() == FIX) {
            return offer.getPrice();
        }
        if (offer.getType() == MONEY) {
            return currencyRate.getRate().add(offer.getPrice());
        }
        BigDecimal percentage = HUNDRED.add(offer.getPrice());
        return currencyRate.getRate().multiply(percentage).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
