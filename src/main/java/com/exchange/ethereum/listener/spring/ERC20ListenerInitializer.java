package com.exchange.ethereum.listener.spring;

import com.exchange.ethereum.jpa.model.CryptoCurrencyJpa;
import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import com.exchange.ethereum.jpa.repository.CryptoNetworkRepository;
import com.exchange.ethereum.listener.blockchain.TransferEventListener;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;

import java.util.List;
import java.util.stream.Collectors;

import static com.exchange.ethereum.utils.Constants.ETHEREUM_NETWORK;
import static com.exchange.ethereum.utils.Constants.TRANSFER_ABI;

@Component
@RequiredArgsConstructor
public class ERC20ListenerInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final Web3j web3j;
    private final CryptoNetworkRepository repository;

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        CryptoNetworkJpa network = repository.findByName(ETHEREUM_NETWORK);
        List<String> erc20Contracts = network.getCryptoCurrencies().stream().map(CryptoCurrencyJpa::getAddress).collect(Collectors.toList());
//        for (String erc20Contract : erc20Contracts) {
//            EthFilter ethFilter = new EthFilter(DefaultBlockParameterName.LATEST, DefaultBlockParameterName.LATEST, erc20Contract);
//            ethFilter.addSingleTopic(transferSignature);
//            TransferEventListener listener = new TransferEventListener();
//            web3j.ethLogFlowable(ethFilter).subscribe(listener);
//        }
//        EthFilter ethFilter = new EthFilter(DefaultBlockParameterName.LATEST, DefaultBlockParameterName.LATEST, erc20Contracts);
//        ethFilter.addSingleTopic(TRANSFER_ABI);
//        TransferEventListener listener = new TransferEventListener();
//        web3j.ethLogFlowable(ethFilter).subscribe(listener);
    }
}
