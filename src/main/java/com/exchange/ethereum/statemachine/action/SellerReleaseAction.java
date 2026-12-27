package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.DealResult;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.DealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_COMPLETED_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_FINISHED_HINT;

@Slf4j
@RequiredArgsConstructor
public class SellerReleaseAction implements Action<UserState, EventType> {

    private final DealService dealService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        try {
            Deal deal = dealService.releaseEscrow(event.getEntityId(), user.getTelegramId());
            String text = String.format(DEAL_COMPLETED_MESSAGE, deal.getId(), deal.getStatus(), deal.getEscrowStatus())
                    + "\n\n" + DEAL_FINISHED_HINT;
            context.getExtendedState().getVariables().put(RESULT,
                    new DealResult(text, dealService.toApi(deal), deal.getRole()));
        } catch (Exception e) {
            context.getExtendedState().getVariables().put(RESULT,
                    new MessageResult("Не удалось завершить сделку: " + e.getMessage(), ResultType.MESSAGE));
        }
    }
}
