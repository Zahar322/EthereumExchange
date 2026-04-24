package com.exchange.ethereum.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class User implements Serializable {

    private Long id;
    private Long telegramId;
    private Account account;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
