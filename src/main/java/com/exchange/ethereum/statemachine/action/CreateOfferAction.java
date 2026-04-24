package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.service.CurrencyRateService;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_SUCCESS_MESSAGE;
import static com.exchange.ethereum.utils.RateUtils.calculateOfferPrice;

@Slf4j
@RequiredArgsConstructor
public class CreateOfferAction implements Action<UserState, EventType> {

    private final OfferService offerService;
    private final CurrencyRateService currencyRateService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        log.info("process setup offer price");
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        Offer offer = session.getOffer();
        CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(session.getCryptoCurrency().getId());
        offerService.createOffer(offer, user.getTelegramId());
        String message = String.format(CREATE_OFFER_SUCCESS_MESSAGE,
                session.getCryptoCurrency().getSymbol(),
                calculateOfferPrice(currencyRate, session.getOffer()),
                offer.getAccountDetail().getBankName(),
                offer.getMinLimit(),
                offer.getMaxLimit());
        context.getExtendedState().getVariables().put(RESULT, new MessageResult(message, MESSAGE));
    }
}
