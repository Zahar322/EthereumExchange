package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.DealApi;
import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.Deal;
import com.exchange.ethereum.domain.model.Offer;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.DealResult;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.DealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_BUYER_HINT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_CREATED_MESSAGE;
import static com.exchange.ethereum.utils.DealUtils.format;

@Slf4j
@RequiredArgsConstructor
public class CreateDealAction implements Action<UserState, EventType> {

    private final DealService dealService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        log.info("create deal for user {}", user.getTelegramId());
        try {
            if (session == null || session.getBuyOffer() == null || session.getFiatAmount() == null) {
                throw new IllegalStateException("Черновик сделки не найден");
            }
            Offer offer = session.getBuyOffer();
            Deal deal = dealService.createDeal(offer.getId(), user.getTelegramId(), session.getFiatAmount());
            String text = String.format(DEAL_CREATED_MESSAGE,
                    deal.getId(),
                    deal.getCryptoCurrency().getSymbol(),
                    format(deal.getFiatAmount()),
                    format(deal.getCryptoAmount()),
                    deal.getCryptoCurrency().getSymbol(),
                    format(deal.getPrice()),
                    deal.getCryptoCurrency().getSymbol(),
                    deal.getPaymentDetails(),
                    deal.getStatus(),
                    deal.getEscrowStatus(),
                    format(deal.getCryptoAmount()),
                    deal.getCryptoCurrency().getSymbol(),
                    DEAL_BUYER_HINT);
            context.getExtendedState().getVariables().put(RESULT,
                    new DealResult(text, dealService.toApi(deal), DealService.ROLE_BUYER));
            context.getExtendedState().getVariables().remove(SESSION);
        } catch (Exception e) {
            log.error("failed create deal", e);
            context.getExtendedState().getVariables().put(RESULT,
                    new MessageResult("Не удалось создать сделку: " + e.getMessage(), ResultType.MESSAGE));
        }
    }
}
