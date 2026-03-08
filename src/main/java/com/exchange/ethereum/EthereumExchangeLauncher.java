package com.exchange.ethereum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class EthereumExchangeLauncher {

    public static void main(String[] args) {
        SpringApplication.run(EthereumExchangeLauncher.class, args);
    }
}
