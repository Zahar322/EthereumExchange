package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.OfferApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.result.BuyOfferResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.BUY_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.BUY_OFFERS;
import static com.exchange.ethereum.utils.CollectionUtils.partition;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.BACK_TO_EXCHANGE_BUTTONS;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

@Service
public class BuyOfferTelegramResultService extends BaseTelegramResultService {

    public BuyOfferTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        BuyOfferResult buyOfferResult = (BuyOfferResult) result;
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        if (!isEmpty(buyOfferResult.getOffers())) {
            List<InlineKeyboardButton> offerButtons = buyOfferResult.getOffers().stream()
                    .map(offer -> new ImmutablePair<>(toEvent(offer), label(offer)))
                    .map(this::createInlineKeyboardButton)
                    .collect(Collectors.toList());
            buttons.addAll(partition(offerButtons, 2).collect(Collectors.toList()));
        }
        buttons.add(createInlineKeyboardButtons(BACK_TO_EXCHANGE_BUTTONS));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), buyOfferResult.getMessage(), replyKeyboard);
    }

    private String label(OfferApi offer) {
        BigDecimal price = offer.getCalculatedPrice() != null ? offer.getCalculatedPrice() : offer.getPrice();
        return String.format("#%s %s %s$",
                offer.getId(),
                offer.getCryptoCurrencySymbol(),
                price == null ? "—" : price.stripTrailingZeros().toPlainString());
    }

    private String toEvent(OfferApi offer) {
        Event event = new BaseEvent(offer.getId(), BUY_OFFER);
        return toJson(event);
    }

    @Override
    public ResultType getResultType() {
        return BUY_OFFERS;
    }
}
