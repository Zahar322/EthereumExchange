package com.exchange.ethereum.listener.blockchain;

import io.reactivex.functions.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.core.methods.response.Log;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class TransferEventListener implements Consumer<Log> {

    @Override
    public void accept(Log event) {
        try {
            String fromAddress = "0x" + event.getTopics().get(1).substring(26);
            String toAddress = "0x" + event.getTopics().get(2).substring(26);
            List<TypeReference<? extends Type>> outputParameters = Arrays.asList(
                    new TypeReference<Uint256>() {}
            );
            List<TypeReference<Type>> params = outputParameters.stream()
                    .map(value -> (TypeReference<Type>) value)
                    .collect(Collectors.toList());
            List<Type> decodedData = FunctionReturnDecoder.decode(event.getData(), params);
            log.info("contract address {}, from address {}, to address {}, token amount {}", event.getAddress(), fromAddress, toAddress, decodedData.get(0).getValue());
        } catch (Exception e) {
            log.error("Unexpected error. Failed listen event ", e);
        }
    }
}
