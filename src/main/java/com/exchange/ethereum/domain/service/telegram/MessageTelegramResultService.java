package com.exchange.ethereum.domain.service.telegram;

import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;

@Service
public class MessageTelegramResultService extends BaseTelegramResultService {

    public MessageTelegramResultService(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    public BotApiMethod<?> createMethod(Result result, Update update) {
        String message = ((MessageResult) result).getMessage();
        return createMessage(getUserId(update), message);
    }

    @Override
    public ResultType getResultType() {
        return MESSAGE;
    }
}
