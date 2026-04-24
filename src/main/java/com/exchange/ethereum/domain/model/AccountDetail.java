package com.exchange.ethereum.domain.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BankAccount.class, name = "bankAccount"),
        @JsonSubTypes.Type(value = CreditCard.class, name = "creditCard")
})
public abstract class AccountDetail implements Serializable {

    private Long id;
    private String bankName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
