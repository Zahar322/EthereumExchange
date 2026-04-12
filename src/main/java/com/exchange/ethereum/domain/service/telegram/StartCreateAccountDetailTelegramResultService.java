package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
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

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.START_CREATE_ACCOUNT_DETAILS;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BANK_ACCOUNT_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREDIT_CARD_MESSAGE;

@Service
public class StartCreateAccountDetailTelegramResultService extends BaseTelegramResultService {

    public StartCreateAccountDetailTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        String message = ((MessageResult) result).getMessage();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        Event creditCard = new BaseEvent(EventType.ADD_CREDIT_CARD);
        Event bankAccount = new BaseEvent(EventType.ADD_BANK_ACCOUNT);
        buttons.add(List.of(createInlineKeyboardButton(CREDIT_CARD_MESSAGE, toJson(creditCard)),
                createInlineKeyboardButton(BANK_ACCOUNT_MESSAGE, toJson(bankAccount))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), message, replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return START_CREATE_ACCOUNT_DETAILS;
    }
}
