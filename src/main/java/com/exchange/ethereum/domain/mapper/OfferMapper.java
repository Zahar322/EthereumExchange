package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.jpa.model.OfferJpa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {AccountMapper.class, AccountDetailMapper.class})
public interface OfferMapper {

    @Mapping(ignore = true, target = "account", source = "account")
    OfferJpa offerToOfferJpa(Offer offer);

    @Mapping(target = "cryptoCurrency", source = "offer", qualifiedByName = "getCryptoCurrency")
    Offer offerApiToOffer(OfferApi offer);

    @Mapping(target = "cryptoCurrencyId", source = "offer", qualifiedByName = "getCryptoCurrencyId")
    OfferApi offerToOfferApi(Offer offer);

    @Mapping(ignore = true, target = "account", source = "account")
    Offer offerJpaToOffer(OfferJpa offer);

    @Named("getCryptoCurrency")
    default CryptoCurrency getCryptoCurrency(OfferApi offer) {
        CryptoCurrency cryptoCurrency = new CryptoCurrency();
        cryptoCurrency.setId(offer.getCryptoCurrencyId());
        return cryptoCurrency;
    }

    @Named("getCryptoCurrencyId")
    default Long getCryptoCurrencyId(Offer offer) {
        return offer.getCryptoCurrency().getId();
    }
}
