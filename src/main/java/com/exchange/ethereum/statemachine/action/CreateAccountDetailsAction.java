package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.api.model.Session;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import com.exchange.ethereum.domain.model.statemachine.result.ReturnResult;
import com.exchange.ethereum.domain.service.AccountDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.ACCOUNT_DETAILS;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.SESSION;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_BANK_ACCOUNT_SUCCESS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_CREDIT_CARD_SUCCESS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.OFFER_RETURN_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.RETURN_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class CreateAccountDetailsAction implements Action<UserState, EventType> {

    private final AccountDetailsService accountDetailsService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("process create account details");
        AccountDetail accountDetail = (AccountDetail) context.getExtendedState().getVariables().get(ACCOUNT_DETAILS);
        accountDetailsService.addAccountDetail(accountDetail, user.getTelegramId());
        Session session = (Session) context.getExtendedState().getVariables().get(SESSION);
        Event initEvent = session.getInitEvent();
        String buttonMessage = String.format(RETURN_MESSAGE, getButtonMessage(initEvent));
        Result result = new ReturnResult(createMessage(accountDetail), buttonMessage, initEvent);
        context.getExtendedState().getVariables().put(RESULT, result);
    }

    private String createMessage(AccountDetail accountDetail) {
        if (accountDetail instanceof BankAccount) {
            BankAccount bankAccount = (BankAccount) accountDetail;
            return String.format(CREATE_BANK_ACCOUNT_SUCCESS_MESSAGE, bankAccount.getBankAccount(), bankAccount.getBankName());
        }
        if (accountDetail instanceof CreditCard) {
            CreditCard creditCard = (CreditCard) accountDetail;
            return String.format(CREATE_CREDIT_CARD_SUCCESS_MESSAGE, creditCard.getCardNumber(), creditCard.getCardHolder(), creditCard.getBankName());
        }
        throw new IllegalStateException("Unsupported account details");
    }

    private String getButtonMessage(Event event) {
        if (event.getEventType() == EventType.RETURN_SELL_OFFER) {
            return OFFER_RETURN_MESSAGE;
        }
        throw new IllegalStateException("Unsupported event type");
    }
}
