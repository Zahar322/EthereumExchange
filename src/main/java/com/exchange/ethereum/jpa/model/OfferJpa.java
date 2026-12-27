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
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "offers")
@Getter
@Setter
public class OfferJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(name = "account_details_id")
    private AccountDetailJpa accountDetail;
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
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private OfferType type;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private OfferStatus status;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
