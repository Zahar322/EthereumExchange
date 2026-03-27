package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.IdleEvent;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Map;

@Service

public class TelegramService {

    private final Map<ResultType, BaseTelegramResultService> telegramResultServices;

    public TelegramService(@Qualifier("telegramResultServices") Map<ResultType, BaseTelegramResultService> telegramResultServices) {
        this.telegramResultServices = telegramResultServices;
    }

    public Event createEvent(Update update) {
        return new IdleEvent();
    }

    public BotApiMethod<?> createMethod(Result result, Update update) {
        return telegramResultServices.get(result.getResultType()).createMethod(result, update);
    }
}
