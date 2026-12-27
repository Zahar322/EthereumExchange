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
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;

import static com.exchange.ethereum.utils.Constants.TelegramMessages.CANCEL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CONFIRM_MESSAGE;

@Service
public class PreviewDealTelegramResultService extends BaseTelegramResultService {

    public PreviewDealTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        String message = ((MessageResult) result).getMessage();
        Event confirmDeal = new BaseEvent(EventType.CONFIRM_DEAL);
        Event cancelDeal = new BaseEvent(EventType.CANCEL_OFFER);
        List<List<InlineKeyboardButton>> buttons = List.of(List.of(
                createInlineKeyboardButton(CONFIRM_MESSAGE, toJson(confirmDeal)),
                createInlineKeyboardButton(CANCEL_MESSAGE, toJson(cancelDeal))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        SendMessage sendMessage = createMessage(getUserId(update), message, replyKeyboard);
        return sendMessage;
    }

    @Override
    public ResultType getResultType() {
        return ResultType.PREVIEW_DEAL;
    }
}
