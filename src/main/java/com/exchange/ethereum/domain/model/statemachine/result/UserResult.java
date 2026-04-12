package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.UserApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.USER;

@Getter
@Setter
@NoArgsConstructor
public class UserResult extends Result {

    private UserApi user;

    public UserResult(UserApi user) {
        this.user = user;
    }

    @Override
    public ResultType getResultType() {
        return USER;
    }
}
