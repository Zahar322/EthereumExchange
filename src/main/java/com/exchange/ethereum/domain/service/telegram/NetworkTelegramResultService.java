package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.api.model.CryptoNetworkApi;
import com.exchange.ethereum.domain.model.statemachine.event.BaseEvent;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.NetworkResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.telegram.BaseTelegramResultService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.NETWORK;

@Service
public class NetworkTelegramResultService extends BaseTelegramResultService {

    public NetworkTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        NetworkResult networkResult = (NetworkResult) result;
        List<InlineKeyboardButton> networkButtons = networkResult.getCryptoNetworks().stream()
                .map(cryptoNetworkApi -> new ImmutablePair<>(toEvent(cryptoNetworkApi), cryptoNetworkApi.getName()))
                .map(this::createInlineKeyboardButton)
                .collect(Collectors.toList());
        List<List<InlineKeyboardButton>> buttons = Collections.singletonList(networkButtons);
        ReplyKeyboard replyKeyboard = createInlineReplyKeyboard(buttons);
        return createMessage(getUserId(update), networkResult.getMessage(), replyKeyboard);
    }

    @Override
    public ResultType getResultType() {
        return NETWORK;
    }

    private String toEvent(CryptoNetworkApi cryptoNetwork) {
        Event event = new BaseEvent(cryptoNetwork.getId(), EventType.NETWORK);
        return toJson(event);
    }
}
