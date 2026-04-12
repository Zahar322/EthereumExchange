package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.Event;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.MessageResult;
import com.exchange.ethereum.domain.model.statemachine.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.ACCOUNT_DETAILS;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.EVENT_KEY;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.CREATE_ACCOUNT_DETAILS;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.PREVIEW_BANK_ACCOUNT_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.PREVIEW_CREDIT_CARD_MESSAGE;

@Slf4j
@RequiredArgsConstructor
public class PreviewAccountDetailsAction implements Action<UserState, EventType> {

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        Event event = (Event) context.getExtendedState().getVariables().get(EVENT_KEY);
        log.info("process preview account details action, event type {}", event.getEventType());
        AccountDetail accountDetail = (AccountDetail) context.getExtendedState().getVariables().get(ACCOUNT_DETAILS);
        accountDetail.setBankName(event.getInput());
        Result result = new MessageResult(createPreviewMessage(accountDetail), CREATE_ACCOUNT_DETAILS);
        context.getExtendedState().getVariables().put(RESULT, result);
        context.getExtendedState().getVariables().put(ACCOUNT_DETAILS, accountDetail);
    }

    private String createPreviewMessage(AccountDetail accountDetail) {
        if (accountDetail instanceof BankAccount) {
            BankAccount bankAccount = (BankAccount) accountDetail;
            return String.format(PREVIEW_BANK_ACCOUNT_MESSAGE, bankAccount.getBankAccount(), bankAccount.getBankName());
        }
        if (accountDetail instanceof CreditCard) {
            CreditCard creditCard = (CreditCard) accountDetail;
            return String.format(PREVIEW_CREDIT_CARD_MESSAGE, creditCard.getCardNumber(), creditCard.getCardHolder(), creditCard.getBankName());
        }
        throw new IllegalStateException("Unsupported account details");
    }
}
