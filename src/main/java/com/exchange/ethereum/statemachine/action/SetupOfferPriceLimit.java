package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Offer;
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

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.PREVIEW_OFFER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_PREVIEW_MESSAGE;
import static com.exchange.ethereum.utils.RateUtils.calculateOfferPrice;

@Slf4j
@RequiredArgsConstructor
public class SetupOfferPriceLimit implements Action<UserState, EventType> {

    private final CurrencyRateService currencyRateService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process setup offer price");
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        Offer offer = session.getOffer();
        CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(session.getCryptoCurrency().getId());
        addPriceLimit(event.getInput(), offer);
        String message = String.format(CREATE_OFFER_PREVIEW_MESSAGE,
                session.getCryptoCurrency().getSymbol(),
                calculateOfferPrice(currencyRate, session.getOffer()),
                offer.getAccountDetail().getBankName(),
                offer.getMinLimit(),
                offer.getMaxLimit());
        context.getExtendedState().getVariables().put(RESULT, new MessageResult(message, PREVIEW_OFFER));
    }

    private void addPriceLimit(String input, Offer offer) {
        String[] limits = input.split("-");
        if (limits.length != 2) {
            throw new IllegalArgumentException("Укажи лимиты в формате 1-1000");
        }
        offer.setMinLimit(new BigDecimal(limits[0].trim()));
        offer.setMaxLimit(new BigDecimal(limits[1].trim()));
    }
}
