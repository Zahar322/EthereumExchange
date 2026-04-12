package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.telegram.BaseTelegramResultService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.Collections;
import java.util.List;

import static com.exchange.ethereum.utils.Constants.TelegramButtons.EXCHANGE_BUTTON;

@Service
public class UserTelegramResultService extends BaseTelegramResultService {

    public UserTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        return createMessage(getUserId(update), toJson(result), createReplyKeyboard(createRow()));
    }

    @Override
    public ResultType getResultType() {
        return ResultType.USER;
    }

    private List<KeyboardRow> createRow() {
        KeyboardRow keyboardButtons = new KeyboardRow();
        keyboardButtons.add(createKeyboardButton(EXCHANGE_BUTTON));
        return Collections.singletonList(keyboardButtons);
    }
}
