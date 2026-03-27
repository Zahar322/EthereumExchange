package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
public class BankAccountJpa extends AccountDetailJpa {

    @Column(name = "account")
    private String bankAccount;
    @Column(name = "bank_name")
    private String bankName;
}
