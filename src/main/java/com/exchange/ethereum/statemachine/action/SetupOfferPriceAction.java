package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.CryptoCurrency;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;
import static com.exchange.ethereum.jpa.model.OfferType.FIX;
import static com.exchange.ethereum.jpa.model.OfferType.MONEY;
import static com.exchange.ethereum.jpa.model.OfferType.PERCENTAGE;
import static com.exchange.ethereum.utils.Constants.HUNDRED;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_SETUP_PRICE_LIMIT_MESSAGE;
import static com.exchange.ethereum.utils.RateUtils.calculateOfferPrice;

@Slf4j
@RequiredArgsConstructor
public class SetupOfferPriceAction implements Action<UserState, EventType> {

    private final CurrencyRateService currencyRateService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("process setup offer price");
        Offer offer = initOffer(event.getInput());
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        CryptoCurrency cryptoCurrency = new CryptoCurrency();
        cryptoCurrency.setId(session.getCryptoCurrency().getId());
        offer.setAccount(user.getAccount());
        offer.setCryptoCurrency(cryptoCurrency);
        offer.setAccountDetail(session.getAccountDetail());
        session.setOffer(offer);
        CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(session.getCryptoCurrency().getId());
        String message = String.format(CREATE_OFFER_SETUP_PRICE_LIMIT_MESSAGE,
                session.getCryptoCurrency().getSymbol(),
                calculateOfferPrice(currencyRate, offer));
        context.getExtendedState().getVariables().put(RESULT, new MessageResult(message, MESSAGE));
    }

    private Offer initOffer(String input) {
        Offer offer = new Offer();
        if (input.endsWith("%")) {
            String percent = input.split("%")[0];
            offer.setType(PERCENTAGE);
            offer.setPrice(new BigDecimal(percent));
        } else if (input.startsWith("+") || input.startsWith("-")) {
            String money = input.substring(1);
            offer.setType(MONEY);
            offer.setPrice(new BigDecimal(money));
        } else {
            offer.setType(FIX);
            offer.setPrice(new BigDecimal(input));
        }
        return offer;
    }
}
