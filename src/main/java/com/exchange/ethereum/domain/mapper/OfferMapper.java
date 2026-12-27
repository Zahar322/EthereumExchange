package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.jpa.model.OfferJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {AccountMapper.class, AccountDetailMapper.class})
public interface OfferMapper {

    @Mapping(ignore = true, target = "account", source = "account")
    @Mapping(target = "id", ignore = true)
    OfferJpa offerToOfferJpa(Offer offer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "cryptoCurrency", source = "offer", qualifiedByName = "getCryptoCurrency")
    @Mapping(target = "accountDetail", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Offer offerApiToOffer(OfferApi offer);

    @Mapping(target = "cryptoCurrencyId", source = "cryptoCurrency.id")
    @Mapping(target = "cryptoCurrencySymbol", source = "cryptoCurrency.symbol")
    @Mapping(target = "accountDetail", source = "offer", qualifiedByName = "accountDetailText")
    OfferApi offerToOfferApi(Offer offer);

    @Mapping(ignore = true, target = "account", source = "account")
    Offer offerJpaToOffer(OfferJpa offer);

    @Named("getCryptoCurrency")
    default CryptoCurrency getCryptoCurrency(OfferApi offer) {
        CryptoCurrency cryptoCurrency = new CryptoCurrency();
        cryptoCurrency.setId(offer.getCryptoCurrencyId());
        return cryptoCurrency;
    }

    @Named("accountDetailText")
    default String accountDetailText(Offer offer) {
        AccountDetail accountDetail = offer.getAccountDetail();
        if (accountDetail instanceof BankAccount) {
            BankAccount bankAccount = (BankAccount) accountDetail;
            return String.format("%s, счет %s", bankAccount.getBankName(), bankAccount.getBankAccount());
        }
        if (accountDetail instanceof CreditCard) {
            CreditCard creditCard = (CreditCard) accountDetail;
            return String.format("%s, карта %s", creditCard.getBankName(), creditCard.getCardNumber());
        }
        return accountDetail != null ? accountDetail.getBankName() : "";
    }
}
