package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.CryptoNetworkApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.NETWORK;

@Getter
@Setter
@NoArgsConstructor
public class NetworkResult extends Result {

    private String message;
    private List<CryptoNetworkApi> cryptoNetworks;

    public NetworkResult(String message, List<CryptoNetworkApi> cryptoNetworks) {
        this.message = message;
        this.cryptoNetworks = cryptoNetworks;
    }

    @Override
    public ResultType getResultType() {
        return NETWORK;
    }
}
