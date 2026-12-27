package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.DealResult;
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

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.DEAL;
import static com.exchange.ethereum.jpa.model.DealStatus.AWAITING_PAYMENT;
import static com.exchange.ethereum.jpa.model.DealStatus.PAID;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CANCEL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.BACK_TO_EXCHANGE_BUTTONS;

@Service
public class DealTelegramResultService extends BaseTelegramResultService {

    public DealTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        DealResult dealResult = (DealResult) result;
        DealApi deal = dealResult.getDeal();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        if (deal != null) {
            Long dealId = deal.getId();
            boolean buyer = "BUYER".equals(dealResult.getRole());
            if (deal.getStatus() == AWAITING_PAYMENT) {
                if (buyer) {
                    buttons.add(List.of(
                            actionButton("Я оплатил", dealId, EventType.BUYER_PAID),
                            actionButton(CANCEL_MESSAGE, dealId, EventType.CANCEL_DEAL)));
                } else {
                    buttons.add(List.of(actionButton(CANCEL_MESSAGE, dealId, EventType.CANCEL_DEAL)));
                }
            } else if (deal.getStatus() == PAID) {
                if (!buyer) {
                    buttons.add(List.of(
                            actionButton("Подтвердить получение оплаты", dealId, EventType.SELLER_RELEASE),
                            actionButton(CANCEL_MESSAGE, dealId, EventType.CANCEL_DEAL)));
                }
            }
        }
        buttons.add(createInlineKeyboardButtons(BACK_TO_EXCHANGE_BUTTONS));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), dealResult.getMessage(), replyKeyboard);
    }

    private InlineKeyboardButton actionButton(String text, Long dealId, EventType eventType) {
        Event event = new BaseEvent(dealId, eventType);
        return createInlineKeyboardButton(text, toJson(event));
    }

    @Override
    public ResultType getResultType() {
        return DEAL;
    }
}
