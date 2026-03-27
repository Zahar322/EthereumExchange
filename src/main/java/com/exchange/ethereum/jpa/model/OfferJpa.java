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
@Table(name = "offers")
@Getter
@Setter
public class OfferJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "account_id")
    private AccountJpa account;
    @OneToOne
    @JoinColumn(name = "crypto_currency_id")
    private CryptoCurrencyJpa cryptoCurrency;
    @Column(name = "price")
    private BigDecimal price;
    @Column(name = "min_limit")
    private BigDecimal minLimit;
    @Column(name = "max_limit")
    private BigDecimal maxLimit;
}
