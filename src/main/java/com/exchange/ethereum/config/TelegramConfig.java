package com.exchange.ethereum.config;

import com.exchange.ethereum.domain.model.statemachine.result.ResultType;
import com.exchange.ethereum.domain.service.telegram.BaseTelegramResultService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

@Configuration
public class TelegramConfig {

    @Bean
    public Map<ResultType, BaseTelegramResultService> telegramResultServices(List<BaseTelegramResultService> services) {
        return services.stream()
                .collect(toMap(BaseTelegramResultService::getResultType, Function.identity()));
    }
}
