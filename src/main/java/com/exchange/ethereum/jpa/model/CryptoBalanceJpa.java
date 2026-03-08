package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "crypto_balance")
@Getter
@Setter
public class CryptoBalanceJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "crypto_account_id")
    private CryptoCurrencyAccountJpa cryptoAccount;
    @OneToOne
    @JoinColumn(name = "crypto_currency_id")
    private CryptoCurrencyJpa cryptoCurrency;
    @Column(name = "balance")
    private BigDecimal balance;
}
