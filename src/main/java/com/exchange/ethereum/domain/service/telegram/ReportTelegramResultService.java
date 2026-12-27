package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.ReportResult;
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

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.REPORT;
import static com.exchange.ethereum.utils.Constants.TelegramButtons.BACK_TO_EXCHANGE_BUTTONS;

@Service
public class ReportTelegramResultService extends BaseTelegramResultService {

    public ReportTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        ReportResult reportResult = (ReportResult) result;
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        for (DealApi deal : reportResult.getActiveDeals()) {
            Event event = new BaseEvent(deal.getId(), EventType.OPEN_DEAL);
            String label = String.format("Открыть сделку #%s (%s)", deal.getId(), deal.getStatus());
            buttons.add(List.of(createInlineKeyboardButton(label, toJson(event))));
        }
        buttons.add(createInlineKeyboardButtons(BACK_TO_EXCHANGE_BUTTONS));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), reportResult.getMessage(), replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return REPORT;
    }
}
