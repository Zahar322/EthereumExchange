package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "deals")
@Getter
@Setter
public class DealJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "offer_id")
    private OfferJpa offer;
    @ManyToOne
    @JoinColumn(name = "buyer_account_id")
    private AccountJpa buyerAccount;
    @ManyToOne
    @JoinColumn(name = "seller_account_id")
    private AccountJpa sellerAccount;
    @ManyToOne
    @JoinColumn(name = "crypto_currency_id")
    private CryptoCurrencyJpa cryptoCurrency;
    @Column(name = "price")
    private BigDecimal price;
    @Column(name = "crypto_amount")
    private BigDecimal cryptoAmount;
    @Column(name = "fiat_amount")
    private BigDecimal fiatAmount;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private DealStatus status;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
