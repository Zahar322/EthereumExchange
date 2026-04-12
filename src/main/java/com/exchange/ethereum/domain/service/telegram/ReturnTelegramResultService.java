package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.model.statemachine.result.ReturnResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.RETURN;

@Service
public class ReturnTelegramResultService extends BaseTelegramResultService {

    public ReturnTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        ReturnResult returnResult = (ReturnResult) result;
        String message = returnResult.getMessage();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        buttons.add(List.of(createInlineKeyboardButton(returnResult.getButtonMessage(), toJson(returnResult.getEvent()))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), message, replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return RETURN;
    }
}
