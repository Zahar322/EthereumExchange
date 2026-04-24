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
import java.time.LocalDateTime;

@Entity
@Table(name = "crypto_currencies")
@Getter
@Setter
public class CryptoCurrencyJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "address")
    private String address;
    @Column(name = "symbol")
    private String symbol;
    @Column(name = "decimals")
    private Integer decimals;
    @ManyToOne
    @JoinColumn(name = "crypto_network_id")
    private CryptoNetworkJpa cryptoNetwork;
    @OneToOne(mappedBy = "cryptoCurrency")
    private CryptoCurrencyRateJpa currencyRate;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
