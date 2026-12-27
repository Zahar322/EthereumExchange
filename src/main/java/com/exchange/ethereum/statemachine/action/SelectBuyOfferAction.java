package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.DealService;
import com.exchange.ethereum.domain.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.math.BigDecimal;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BUY_OFFER_SELECTED_MESSAGE;
import static com.exchange.ethereum.utils.DealUtils.format;
import static com.exchange.ethereum.utils.DealUtils.paymentDetails;

@Slf4j
@RequiredArgsConstructor
public class SelectBuyOfferAction implements Action<UserState, EventType> {

    private final OfferService offerService;
    private final DealService dealService;
    private final String message;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("select buy offer {}", event.getEntityId());
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        if (session == null) {
            session = new Session();
        }
        try {
            Offer offer = offerService.findForBuy(event.getEntityId(), user.getAccount().getId());
            BigDecimal unitPrice = dealService.resolveUnitPrice(offer);
            session.setBuyOffer(offer);
            session.setFiatAmount(null);
            session.setCryptoAmount(null);
            session.setUnitPrice(unitPrice);
            String text = String.format(message,
                    offer.getCryptoCurrency().getSymbol(),
                    format(unitPrice),
                    offer.getCryptoCurrency().getSymbol(),
                    format(offer.getMinLimit()),
                    format(offer.getMaxLimit()),
                    paymentDetails(offer));
            context.getExtendedState().getVariables().put(SESSION, session);
            context.getExtendedState().getVariables().put(RESULT, new MessageResult(text, ResultType.MESSAGE));
        } catch (Exception e) {
            session.setBuyOffer(null);
            context.getExtendedState().getVariables().put(SESSION, session);
            context.getExtendedState().getVariables().put(RESULT, new MessageResult("Не удалось выбрать объявление: " + e.getMessage(), ResultType.MESSAGE));
        }
    }
}
