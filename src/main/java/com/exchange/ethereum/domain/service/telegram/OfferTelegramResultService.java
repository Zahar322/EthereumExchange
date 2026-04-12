package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.result.OfferResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.telegram.BaseTelegramResultService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.CREATE_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.OFFERS;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_MESSAGE;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

@Service
public class OfferTelegramResultService extends BaseTelegramResultService {

    public OfferTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        OfferResult offerResult = (OfferResult) result;
        List<OfferApi> offers = offerResult.getOffers();
        if (isEmpty(offers)) {
            BaseEvent baseEvent = new BaseEvent(CREATE_OFFER);
            InlineKeyboardButton inlineKeyboardButton = createInlineKeyboardButton(CREATE_OFFER_MESSAGE, toJson(baseEvent));
            List<List<InlineKeyboardButton>> buttons = List.of(List.of(inlineKeyboardButton));
            ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
            return createMessage(getUserId(update), offerResult.getMessage(), replyKeyboard);
        }
        return null;
    }

    @Override
    public ResultType getResultType() {
        return OFFERS;
    }
}
