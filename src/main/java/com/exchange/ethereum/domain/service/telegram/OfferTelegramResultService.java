package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.OfferResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.jpa.model.OfferStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.CANCEL_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.CREATE_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.OFFERS;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.OFFER_CANCELED_LABEL;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.OFFER_CANCEL_BUTTON;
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

        StringBuilder message = new StringBuilder();
        if (offerResult.getMessage() != null && !offerResult.getMessage().isBlank()) {
            message.append(offerResult.getMessage()).append("\n\n");
        }
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        for (OfferApi offer : offers) {
            message.append(formatOffer(offer)).append("\n\n");
            if (offer.getStatus() == OfferStatus.ACTIVE && offer.getId() != null) {
                BaseEvent cancelEvent = new BaseEvent(offer.getId(), CANCEL_OFFER);
                buttons.add(List.of(createInlineKeyboardButton(
                        String.format(OFFER_CANCEL_BUTTON, offer.getId()), toJson(cancelEvent))));
            }
        }
        BaseEvent createEvent = new BaseEvent(CREATE_OFFER);
        buttons.add(List.of(createInlineKeyboardButton(CREATE_OFFER_MESSAGE, toJson(createEvent))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), message.toString(), replyKeyboard);
    }

    private String formatOffer(OfferApi offer) {
        String status = offer.getStatus() == OfferStatus.ACTIVE ? "активно" : OFFER_CANCELED_LABEL;
        BigDecimal price = offer.getCalculatedPrice() != null ? offer.getCalculatedPrice() : offer.getPrice();
        return String.format("#%s %s\nСтатус: %s\nЦена: %s$ (%s)\nЛимиты: %s – %s$\nОплата: %s",
                offer.getId(),
                offer.getCryptoCurrencySymbol(),
                status,
                format(price),
                offer.getType(),
                format(offer.getMinLimit()),
                format(offer.getMaxLimit()),
                offer.getAccountDetail());
    }

    private String format(BigDecimal value) {
        return value == null ? "—" : value.stripTrailingZeros().toPlainString();
    }

    @Override
    public ResultType getResultType() {
        return OFFERS;
    }
}
