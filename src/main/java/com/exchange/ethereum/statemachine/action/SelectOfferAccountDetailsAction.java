package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.CurrencyRate;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.service.AccountDetailsService;
import com.exchange.ethereum.domain.service.CurrencyRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_SETUP_PRICE_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class SelectOfferAccountDetailsAction implements Action<UserState, EventType> {

    private final CurrencyRateService currencyRateService;
    private final AccountDetailsService accountDetailsService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process select offer account details");
        AccountDetail accountDetail = accountDetailsService.findByIdAndAccountId(user.getAccount().getId(), event.getEntityId());
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        session.setAccountDetail(accountDetail);
        CurrencyRate currencyRate = currencyRateService.findByCryptoCurrencyId(session.getCryptoCurrency().getId());
        context.getExtendedState().getVariables().put(SESSION, session);
        String message = String.format(CREATE_OFFER_SETUP_PRICE_MESSAGE,
                session.getCryptoCurrency().getSymbol(),
                session.getCryptoCurrency().getSymbol(),
                currencyRate.getRate());
        context.getExtendedState().getVariables().put(RESULT, new MessageResult(message, MESSAGE));
    }
}
