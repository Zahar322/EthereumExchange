package com.exchange.ethereum.api.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BankAccountApi.class, name = "bankAccount"),
        @JsonSubTypes.Type(value = CreditCardApi.class, name = "creditCard")
})
@Schema(anyOf = {
        BankAccountApi.class,
        CreditCardApi.class
})
@Getter
@Setter
public abstract class AccountDetailApi {

    private Long id;
    private String bankName;
}
