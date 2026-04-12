package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.CryptoCurrencyApi;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.CurrencyResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.CryptoCurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.util.List;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;

@Slf4j
@RequiredArgsConstructor
public class CurrencyAction implements Action<UserState, EventType> {

    private final String message;
    private final CryptoCurrencyService cryptoCurrencyService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process currency action, event type {}", event.getEventType());
        List<CryptoCurrencyApi> currencies = cryptoCurrencyService.findAllByNetworkId(event.getEntityId());
        Result result = new CurrencyResult(message, currencies);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
