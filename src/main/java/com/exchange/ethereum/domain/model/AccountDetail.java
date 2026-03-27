package com.exchange.ethereum.domain.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BankAccount.class, name = "bankAccount"),
        @JsonSubTypes.Type(value = CreditCard.class, name = "creditCard")
})
public abstract class AccountDetail {

    private Long id;
}
