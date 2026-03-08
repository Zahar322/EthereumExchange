package com.exchange.ethereum.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "blockchain")
public class BlockchainNetworks {

    private Map<String, BlockchainNetwork> networks;

    @Getter
    @Setter
    public static class BlockchainNetwork {

        private String nodeUrl;
        private String transferAbi;
    }
}
