package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.START_EXCHANGE;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.COMMON_BUTTONS;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.EXCHANGE_BUTTONS;

@Service
public class StartExchangeTelegramResultService extends BaseTelegramResultService {

    public StartExchangeTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        String message = ((MessageResult) result).getMessage();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        buttons.add(createInlineKeyboardButtons(EXCHANGE_BUTTONS));
        buttons.add(createInlineKeyboardButtons(COMMON_BUTTONS));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), message, replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return START_EXCHANGE;
    }
}
