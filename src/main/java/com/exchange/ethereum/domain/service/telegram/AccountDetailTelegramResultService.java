package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.AccountDetailResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.ADD_ACCOUNT_DETAILS;
import static com.exchange.ethereum.utils.CollectionUtils.partition;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_ACCOUNT_DETAILS_MESSAGE;

@Service
public class AccountDetailTelegramResultService extends BaseTelegramResultService {

    public AccountDetailTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        AccountDetailResult detailResult = (AccountDetailResult) result;
        List<InlineKeyboardButton> currencyButtons = detailResult.getAccountDetails().stream()
                .map(detail -> new ImmutablePair<>(toEvent(detail), detail.getBankName()))
                .map(this::createInlineKeyboardButton)
                .collect(Collectors.toList());
        List<List<InlineKeyboardButton>> buttons = partition(currencyButtons, 2).collect(Collectors.toList());
        Event event = new BaseEvent(ADD_ACCOUNT_DETAILS);
        buttons.add(List.of(createInlineKeyboardButton(CREATE_ACCOUNT_DETAILS_MESSAGE, toJson(event))));
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), detailResult.getMessage(), replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return ResultType.ACCOUNT_DETAIL;
    }

    private String toEvent(AccountDetail accountDetail) {
        Event event = new BaseEvent(accountDetail.getId(), EventType.ACCOUNT_DETAILS);
        return toJson(event);
    }
}
