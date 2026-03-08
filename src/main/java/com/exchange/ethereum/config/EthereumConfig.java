package com.exchange.ethereum.config;

import com.exchange.ethereum.jpa.model.CryptoCurrencyJpa;
import com.exchange.ethereum.jpa.model.CryptoNetworkJpa;
import com.exchange.ethereum.jpa.repository.CryptoNetworkRepository;
import com.exchange.ethereum.listener.blockchain.TransferEventListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.http.HttpService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.exchange.ethereum.utils.Constants.ETHEREUM_NETWORK;
import static com.exchange.ethereum.utils.Constants.TRANSFER_ABI;
import static java.util.stream.Collectors.toMap;

@Configuration
public class EthereumConfig {

//    @Bean
//    public EthFilter eventFilter(@Value("${ethereum.transfer-abi}") String transferSignature,
//                                 CryptoNetworkRepository repository) {
//        CryptoNetworkJpa network = repository.findByName(ETHEREUM_NETWORK);
//        List<String> erc20Contracts = network.getCryptoCurrencies().stream().map(CryptoCurrencyJpa::getAddress).collect(Collectors.toList());
//        EthFilter ethFilter = new EthFilter(DefaultBlockParameterName.LATEST, DefaultBlockParameterName.LATEST, erc20Contracts);
//        ethFilter.addSingleTopic(transferSignature);
//        return ethFilter;
//    }

//    @Bean
//    public EthFilter eventFilter() {
//        EthFilter ethFilter = new EthFilter(DefaultBlockParameterName.LATEST, DefaultBlockParameterName.LATEST, "0xC02aaA39b223FE8D0A0e5C4F27eAD9083C756Cc2");
//        ethFilter.addSingleTopic(TRANSFER_ABI);
//        return ethFilter;
//    }
//
//    @Bean
//    public Web3j ethereumClient(@Value("${ethereum.node-url}") String nodeUrl,
//                                EthFilter ethFilter) {
//        Web3j web3j = Web3j.build(new HttpService(nodeUrl));
//        TransferEventListener listener = new TransferEventListener();
//        web3j.ethLogFlowable(ethFilter).subscribe(listener);
//        return web3j;
//    }

    @Bean
    public Web3j ethereumClient(@Value("${ethereum.node-url}") String nodeUrl) {
        return Web3j.build(new HttpService(nodeUrl));
    }

    @Bean
    public Map<String, Web3j> web3Clients(BlockchainNetworks networks) {
        return networks.getNetworks().entrySet().stream()
                .collect(toMap(Map.Entry::getKey, entry -> Web3j.build(new HttpService(entry.getValue().getNodeUrl()))));
    }
}
