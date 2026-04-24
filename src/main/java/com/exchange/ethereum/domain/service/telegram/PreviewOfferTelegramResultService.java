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

import static com.exchange.ethereum.utils.Constants.TelegramMessages.CANCEL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CONFIRM_MESSAGE;

@Service
public class PreviewOfferTelegramResultService extends BaseTelegramResultService {

    public PreviewOfferTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        String message = ((MessageResult) result).getMessage();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        Event confirmOffer = new BaseEvent(EventType.CONFIRM_OFFER);
        Event cancelOffer = new BaseEvent(EventType.CANCEL_OFFER);
        buttons.add(List.of(createInlineKeyboardButton(CONFIRM_MESSAGE, toJson(confirmOffer)),
                createInlineKeyboardButton(CANCEL_MESSAGE, toJson(cancelOffer))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), message, replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return ResultType.PREVIEW_OFFER;
    }
}
