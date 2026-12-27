package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.DealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.math.BigDecimal;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_PREVIEW_MESSAGE;
import static com.exchange.ethereum.utils.DealUtils.format;
import static com.exchange.ethereum.utils.DealUtils.paymentDetails;

@Slf4j
@RequiredArgsConstructor
public class PrepareDealPreviewAction implements Action<UserState, EventType> {

    private final DealService dealService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        log.info("prepare deal preview, input {}", event.getInput());
        try {
            if (session == null || session.getBuyOffer() == null) {
                throw new IllegalStateException("Объявление не выбрано");
            }
            BigDecimal fiatAmount = parseAmount(event.getInput());
            Offer offer = session.getBuyOffer();
            BigDecimal unitPrice = session.getUnitPrice() != null
                    ? session.getUnitPrice()
                    : dealService.resolveUnitPrice(offer);
            BigDecimal cryptoAmount = dealService.calculateCryptoAmount(offer, fiatAmount, unitPrice);
            session.setUnitPrice(unitPrice);
            session.setFiatAmount(fiatAmount);
            session.setCryptoAmount(cryptoAmount);
            context.getExtendedState().getVariables().put(SESSION, session);
            String text = String.format(DEAL_PREVIEW_MESSAGE,
                    offer.getCryptoCurrency().getSymbol(),
                    format(cryptoAmount),
                    offer.getCryptoCurrency().getSymbol(),
                    format(unitPrice),
                    offer.getCryptoCurrency().getSymbol(),
                    format(fiatAmount),
                    paymentDetails(offer));
            context.getExtendedState().getVariables().put(RESULT, new MessageResult(text, ResultType.PREVIEW_DEAL));
        } catch (Exception e) {
            if (session != null) {
                session.setFiatAmount(null);
                session.setCryptoAmount(null);
                context.getExtendedState().getVariables().put(SESSION, session);
            }
            String error = e.getMessage() != null ? e.getMessage() : "не удалось рассчитать сделку";
            context.getExtendedState().getVariables().put(RESULT,
                    new MessageResult(String.format("Некорректная сумма: %s. Введи сумму ещё раз в USD.", error), ResultType.MESSAGE));
        }
    }

    private BigDecimal parseAmount(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("пустой ввод");
        }
        String normalized = input.trim().replace(',', '.').replace("$", "").replace(" ", "");
        BigDecimal amount = new BigDecimal(normalized);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("сумма должна быть больше нуля");
        }
        return amount;
    }
}
