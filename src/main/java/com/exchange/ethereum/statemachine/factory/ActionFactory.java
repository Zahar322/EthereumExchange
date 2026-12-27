package com.exchange.ethereum.statemachine.factory;

import com.exchange.ethereum.domain.mapper.UserMapper;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.service.AccountDetailsService;
import com.exchange.ethereum.domain.service.CryptoCurrencyService;
import com.exchange.ethereum.domain.service.CryptoNetworkService;
import com.exchange.ethereum.domain.service.CurrencyRateService;
import com.exchange.ethereum.domain.service.DealService;
import com.exchange.ethereum.domain.service.OfferService;
import com.exchange.ethereum.domain.service.ReportService;
import com.exchange.ethereum.domain.service.UserService;
import com.exchange.ethereum.statemachine.action.AccountDetailsAction;
import com.exchange.ethereum.statemachine.action.AddBankAccountAction;
import com.exchange.ethereum.statemachine.action.BuyOffersAction;
import com.exchange.ethereum.statemachine.action.BuyerPaidAction;
import com.exchange.ethereum.statemachine.action.CancelDealAction;
import com.exchange.ethereum.statemachine.action.CancelOfferAction;
import com.exchange.ethereum.statemachine.action.CreateAccountDetailsAction;
import com.exchange.ethereum.statemachine.action.CreateDealAction;
import com.exchange.ethereum.statemachine.action.CreateOfferAction;
import com.exchange.ethereum.statemachine.action.CurrencyAction;
import com.exchange.ethereum.statemachine.action.IdleAction;
import com.exchange.ethereum.statemachine.action.InitAction;
import com.exchange.ethereum.statemachine.action.MessageAction;
import com.exchange.ethereum.statemachine.action.NetworkAction;
import com.exchange.ethereum.statemachine.action.OfferAction;
import com.exchange.ethereum.statemachine.action.OpenDealAction;
import com.exchange.ethereum.statemachine.action.PrepareDealPreviewAction;
import com.exchange.ethereum.statemachine.action.PreviewAccountDetailsAction;
import com.exchange.ethereum.statemachine.action.ReportAction;
import com.exchange.ethereum.statemachine.action.SelectAccountDetailsTypeAction;
import com.exchange.ethereum.statemachine.action.SelectBuyOfferAction;
import com.exchange.ethereum.statemachine.action.SelectOfferAccountDetailsAction;
import com.exchange.ethereum.statemachine.action.SellerReleaseAction;
import com.exchange.ethereum.statemachine.action.SetupOfferPriceAction;
import com.exchange.ethereum.statemachine.action.SetupOfferPriceLimit;
import lombok.RequiredArgsConstructor;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActionFactory {

    private final UserMapper userMapper;
    private final UserService userService;
    private final OfferService offerService;
    private final CryptoNetworkService cryptoNetworkService;
    private final CryptoCurrencyService cryptoCurrencyService;
    private final AccountDetailsService accountDetailsService;
    private final CurrencyRateService currencyRateService;
    private final DealService dealService;
    private final ReportService reportService;

    public Action<UserState, EventType> init() {
        return new InitAction(userService);
    }

    public Action<UserState, EventType> idle() {
        return new IdleAction(userMapper);
    }

    public Action<UserState, EventType> message(String message) {
        return new MessageAction(message);
    }

    public Action<UserState, EventType> cryptoNetwork(String message) {
        return new NetworkAction(message, cryptoNetworkService);
    }

    public Action<UserState, EventType> cryptoCurrency(String message) {
        return new CurrencyAction(message, cryptoCurrencyService);
    }

    public Action<UserState, EventType> accountDetails(String message) {
        return new AccountDetailsAction(message, cryptoCurrencyService);
    }

    public Action<UserState, EventType> offer(String message) {
        return new OfferAction(message, offerService);
    }

    public Action<UserState, EventType> selectAccountDetails(String message) {
        return new SelectAccountDetailsTypeAction(message);
    }

    public Action<UserState, EventType> addBankAccount() {
        return new AddBankAccountAction();
    }

    public Action<UserState, EventType> previewAccountDetails() {
        return new PreviewAccountDetailsAction();
    }

    public Action<UserState, EventType> createAccountDetailsAction() {
        return new CreateAccountDetailsAction(accountDetailsService);
    }

    public Action<UserState, EventType> selectOfferAccountDetails() {
        return new SelectOfferAccountDetailsAction(currencyRateService, accountDetailsService);
    }

    public Action<UserState, EventType> setupOfferPriceAction() {
        return new SetupOfferPriceAction(currencyRateService);
    }

    public Action<UserState, EventType> setupOfferPriceLimit() {
        return new SetupOfferPriceLimit(currencyRateService);
    }

    public Action<UserState, EventType> createOffer() {
        return new CreateOfferAction(offerService, currencyRateService);
    }

    public Action<UserState, EventType> buyOffers(String message) {
        return new BuyOffersAction(message, offerService);
    }

    public Action<UserState, EventType> selectBuyOffer(String message) {
        return new SelectBuyOfferAction(offerService, dealService, message);
    }

    public Action<UserState, EventType> prepareDealPreview() {
        return new PrepareDealPreviewAction(dealService);
    }

    public Action<UserState, EventType> createDeal() {
        return new CreateDealAction(dealService);
    }

    public Action<UserState, EventType> cancelOffer() {
        return new CancelOfferAction(offerService);
    }

    public Action<UserState, EventType> report() {
        return new ReportAction(reportService);
    }

    public Action<UserState, EventType> openDeal() {
        return new OpenDealAction(dealService);
    }

    public Action<UserState, EventType> buyerPaid() {
        return new BuyerPaidAction(dealService);
    }

    public Action<UserState, EventType> sellerRelease() {
        return new SellerReleaseAction(dealService);
    }

    public Action<UserState, EventType> cancelDeal() {
        return new CancelDealAction(dealService);
    }
}
