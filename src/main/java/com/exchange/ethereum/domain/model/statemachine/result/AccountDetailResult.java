package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.domain.model.AccountDetail;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.ACCOUNT_DETAIL;

@Getter
@Setter
@NoArgsConstructor
public class AccountDetailResult extends Result {

    private String message;
    private List<AccountDetail> accountDetails;

    public AccountDetailResult(String message, List<AccountDetail> accountDetails) {
        this.message = message;
        this.accountDetails = accountDetails;
    }

    @Override
    public ResultType getResultType() {
        return ACCOUNT_DETAIL;
    }
}
