package com.exchange.ethereum.bot;

import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.StateService;
import com.exchange.ethereum.domain.service.TelegramService;
import com.exchange.ethereum.domain.service.UserService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

import static java.util.Optional.ofNullable;

@Slf4j
@Component
public class ExchangeBot extends TelegramLongPollingBot {

    private final String name;
    private final UserService userService;
    private final StateService stateService;
    private final TelegramService telegramService;

    public ExchangeBot(@Value("${telegram.bot.token}") String botToken,
                       @Value("${telegram.bot.name}") String name,
                       UserService userService,
                       StateService stateService,
                       TelegramService telegramService) {
        super(botToken);
        this.name = name;
        this.userService = userService;
        this.stateService = stateService;
        this.telegramService = telegramService;
    }

    @Override
    @SneakyThrows
    public void onUpdateReceived(Update update) {
        Message message = ofNullable(update.getMessage()).orElseGet(() -> update.getCallbackQuery().getMessage());
        Long chatId = message.getChatId();
        Event event = telegramService.createEvent(update);
        Result result = userService.findUserByTelegramId(chatId)
                .map(user -> stateService.processEvent(user, event))
                .orElseGet(() -> stateService.initStateMachine(chatId));
        execute(telegramService.createMethod(result, update));
    }

    @Override
    public String getBotUsername() {
        return name;
    }
}
