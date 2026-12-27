package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.DealResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.DealUtils.dealHint;
import static com.exchange.ethereum.utils.DealUtils.dealInfo;

@Slf4j
@RequiredArgsConstructor
public class OpenDealAction implements Action<UserState, EventType> {

    private final com.exchange.ethereum.domain.service.DealService dealService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        try {
            Deal deal = dealService.getDealForUser(event.getEntityId(), user.getTelegramId());
            context.getExtendedState().getVariables().put(RESULT,
                    new DealResult(dealInfo(deal) + "\n\n" + dealHint(deal), dealService.toApi(deal), deal.getRole()));
        } catch (Exception e) {
            context.getExtendedState().getVariables().put(RESULT,
                    new com.exchange.ethereum.domain.model.statemachine.result.MessageResult(
                            "Не удалось открыть сделку: " + e.getMessage(),
                            com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE));
        }
    }
}
