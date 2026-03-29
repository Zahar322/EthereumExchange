package com.exchange.ethereum.domain.service;

import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseTelegramResultService {

    private final ObjectMapper objectMapper;

    public abstract BotApiMethod<?> createMethod(Result result, Update update);

    public abstract ResultType getResultType();

    public Long getUserId(Update update) {
        Message message = ofNullable(update.getMessage()).orElseGet(() -> update.getCallbackQuery().getMessage());
        return message.getChatId();
    }

    public SendMessage createMessage(Long chatId,
                                     String message,
                                     ReplyKeyboard replyKeyboard) {
        SendMessage sendMessage = createMessage(chatId, message);
        sendMessage.setReplyMarkup(replyKeyboard);
        return sendMessage;
    }

    public SendMessage createMessage(Long chatId, String message) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId.toString());
        sendMessage.setText(message);
        return sendMessage;
    }

    public ReplyKeyboard createReplyKeyboard(List<KeyboardRow> rows) {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup();
        replyKeyboardMarkup.setKeyboard(rows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        return replyKeyboardMarkup;
    }

    public KeyboardButton createKeyboardButton(String text) {
        return new KeyboardButton(text);
    }

    public ReplyKeyboard createInlineReplyKeyboard(List<List<InlineKeyboardButton>> keyboard) {
        return new InlineKeyboardMarkup(keyboard);
    }

    public List<InlineKeyboardButton> createInlineKeyboardButtons(Map<EventType, String> buttons) {
        return buttons.entrySet().stream()
                .map(entry -> new ImmutablePair<>(toEvent(entry.getKey()), entry.getValue()))
                .map(this::createInlineKeyboardButton)
                .collect(Collectors.toList());
    }

    public InlineKeyboardButton createInlineKeyboardButton(Pair<String, String> pair) {
        return createInlineKeyboardButton(pair.getValue(), pair.getKey());
    }

    public InlineKeyboardButton createInlineKeyboardButton(String text, String callbackData) {
        InlineKeyboardButton inlineKeyboardButton = new InlineKeyboardButton();
        inlineKeyboardButton.setText(text);
        inlineKeyboardButton.setCallbackData(callbackData);
        return inlineKeyboardButton;
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.error("Unexpected error. Make json failed", e);
            return null;
        }
    }

    private String toEvent(EventType eventType) {
        BaseEvent baseEvent = new BaseEvent(eventType);
        return toJson(baseEvent);
    }
}
