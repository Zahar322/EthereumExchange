package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.CryptoCurrencyApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CurrencyResult extends Result {

    private String message;
    private List<CryptoCurrencyApi> cryptoCurrencies;

    public CurrencyResult(String message, List<CryptoCurrencyApi> cryptoCurrencies) {
        this.message = message;
        this.cryptoCurrencies = cryptoCurrencies;
    }

    @Override
    public ResultType getResultType() {
        return ResultType.CURRENCY;
    }
}
