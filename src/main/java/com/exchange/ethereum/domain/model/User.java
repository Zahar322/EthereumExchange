package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {

    private Long id;
    private Long telegramId;
    private Account account;
}
