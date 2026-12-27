package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.telegram.BaseTelegramResultService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Map;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.BUY;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.INPUT;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.OFFERS_LIST;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.REPORT;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.SELL;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.BUY_BUTTON;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.EXCHANGE_BUTTON;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.MY_OFFERS_BUTTON;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.REPORT_BUTTON;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.SELL_BUTTON;
import static java.util.Optional.ofNullable;

@Slf4j
@Service
public class TelegramService {

    private final ObjectMapper objectMapper;
    private final Map<ResultType, BaseTelegramResultService> telegramResultServices;

    public TelegramService(ObjectMapper objectMapper,
                           @Qualifier("telegramResultServices") Map<ResultType, BaseTelegramResultService> telegramResultServices) {
        this.objectMapper = objectMapper;
        this.telegramResultServices = telegramResultServices;
    }

    public Event createEvent(Update update) {
        String message = ofNullable(update.getMessage()).map(Message::getText).orElse(null);
        if (message != null) {
            return createMessageEvent(message);
        }
        return createCallbackEvent(update.getCallbackQuery());
    }

    private Event createMessageEvent(String message) {
        if (EXCHANGE_BUTTON.equals(message)) {
            return new BaseEvent(EventType.START_EXCHANGE);
        }
        if (BUY_BUTTON.equals(message) || BUY.name().equals(message)) {
            return new BaseEvent(BUY);
        }
        if (SELL_BUTTON.equals(message) || SELL.name().equals(message)) {
            return new BaseEvent(SELL);
        }
        if (MY_OFFERS_BUTTON.equals(message)) {
            return new BaseEvent(OFFERS_LIST);
        }
        if (REPORT_BUTTON.equals(message)) {
            return new BaseEvent(REPORT);
        }
        return new BaseEvent(message, EventType.INPUT);
    }

    private Event createCallbackEvent(CallbackQuery callbackQuery) {
        try {
            return objectMapper.readValue(callbackQuery.getData(), Event.class);
        } catch (Exception e) {
            log.error("Unexpected error. Failed create callback event ", e);
            return new BaseEvent(INPUT);
        }
    }

    public BotApiMethod<?> createMethod(Result result, Update update) {
        return telegramResultServices.get(result.getResultType()).createMethod(result, update);
    }
}
