package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "credit_cards")
@Getter
@Setter
public class CreditCardJpa extends AccountDetailJpa {

    @Column(name = "card_number")
    private String cardNumber;
    @Column(name = "card_holder")
    private String cardHolder;
}
