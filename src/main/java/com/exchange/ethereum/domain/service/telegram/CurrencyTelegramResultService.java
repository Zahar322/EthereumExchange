package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.CryptoCurrencyApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.CurrencyResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.utils.CollectionUtils.partition;

@Service
public class CurrencyTelegramResultService extends BaseTelegramResultService {

    public CurrencyTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        CurrencyResult currencyResult = (CurrencyResult) result;
        List<InlineKeyboardButton> currencyButtons = currencyResult.getCryptoCurrencies().stream()
                .map(currency -> new ImmutablePair<>(toEvent(currency), currency.getSymbol()))
                .map(this::createInlineKeyboardButton)
                .collect(Collectors.toList());
        List<List<InlineKeyboardButton>> buttons = partition(currencyButtons, 3).collect(Collectors.toList());
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), currencyResult.getMessage(), replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return ResultType.CURRENCY;
    }

    private String toEvent(CryptoCurrencyApi cryptoCurrency) {
        Event event = new BaseEvent(cryptoCurrency.getId(), EventType.CRYPTO_CURRENCY);
        return toJson(event);
    }
}
