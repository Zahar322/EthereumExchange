package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.CryptoNetworkApi;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.NetworkResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.service.CryptoNetworkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import java.util.List;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;

@Slf4j
@RequiredArgsConstructor
public class NetworkAction implements Action<UserState, EventType> {

    private final String message;
    private final CryptoNetworkService cryptoNetworkService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        log.info("process network action");
        List<CryptoNetworkApi> cryptoNetworks = cryptoNetworkService.getCryptoNetwork();
        Result result = new NetworkResult(message, cryptoNetworks);
        context.getExtendedState().getVariables().put(RESULT, result);
    }
}
