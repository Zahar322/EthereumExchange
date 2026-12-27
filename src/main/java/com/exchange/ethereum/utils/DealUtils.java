package com.exchange.ethereum.utils;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.jpa.model.DealStatus;
import com.exchange.ethereum.jpa.model.EscrowStatus;

import java.math.BigDecimal;

import static com.exchange.ethereum.domain.service.DealService.ROLE_BUYER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_BUYER_HINT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_FINISHED_HINT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_INFO_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_SELLER_HINT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_SELLER_RELEASE_HINT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_WAIT_SELLER_HINT;

public class DealUtils {

    public static String format(BigDecimal value) {
        return value == null ? "—" : value.stripTrailingZeros().toPlainString();
    }

    public static String paymentDetails(Offer offer) {
        return paymentDetails(offer != null ? offer.getAccountDetail() : null);
    }

    public static String paymentDetails(AccountDetail accountDetail) {
        if (accountDetail instanceof BankAccount) {
            BankAccount bankAccount = (BankAccount) accountDetail;
            return String.format("%s, счет %s", bankAccount.getBankName(), bankAccount.getBankAccount());
        }
        if (accountDetail instanceof CreditCard) {
            CreditCard creditCard = (CreditCard) accountDetail;
            return String.format("%s, карта %s", creditCard.getBankName(), creditCard.getCardNumber());
        }
        return accountDetail != null && accountDetail.getBankName() != null ? accountDetail.getBankName() : "не указан";
    }

    public static String dealInfo(Deal deal) {
        return String.format(DEAL_INFO_MESSAGE,
                deal.getId(),
                format(deal.getCryptoAmount()),
                deal.getCryptoCurrency() != null ? deal.getCryptoCurrency().getSymbol() : "",
                format(deal.getFiatAmount()),
                format(deal.getPrice()),
                deal.getCryptoCurrency() != null ? deal.getCryptoCurrency().getSymbol() : "",
                deal.getPaymentDetails(),
                deal.getStatus(),
                deal.getEscrowStatus(),
                ROLE_BUYER.equals(deal.getRole()) ? "покупатель" : "продавец");
    }

    public static String dealHint(Deal deal) {
        DealStatus status = deal.getStatus();
        if (status == DealStatus.COMPLETED || status == DealStatus.CANCELLED) {
            return DEAL_FINISHED_HINT;
        }
        boolean buyer = ROLE_BUYER.equals(deal.getRole());
        if (status == DealStatus.AWAITING_PAYMENT) {
            return buyer ? DEAL_BUYER_HINT : DEAL_SELLER_HINT;
        }
        if (status == DealStatus.PAID) {
            return buyer ? DEAL_WAIT_SELLER_HINT : DEAL_SELLER_RELEASE_HINT;
        }
        return DEAL_FINISHED_HINT;
    }

    public static String dealLine(DealApi deal) {
        return String.format("#%s %s %s за %s$ (%s, эскроу %s)",
                deal.getId(),
                format(deal.getCryptoAmount()),
                deal.getCryptoCurrencySymbol(),
                format(deal.getFiatAmount()),
                deal.getStatus(),
                deal.getEscrowStatus());
    }
}
