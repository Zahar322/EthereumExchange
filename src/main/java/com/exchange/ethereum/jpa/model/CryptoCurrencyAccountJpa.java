package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "crypto_currency_accounts")
@Getter
@Setter
public class CryptoCurrencyAccountJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "private_key")
    private String privateKey;
    @Column(name = "password")
    private String password;
    @Column(name = "address")
    private String address;
    @OneToOne
    @JoinColumn(name = "crypto_network_id")
    private CryptoNetworkJpa cryptoNetwork;
    @ManyToOne
    @JoinColumn(name = "account_id")
    private AccountJpa account;
    @OneToMany(mappedBy = "cryptoAccount", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<CryptoBalanceJpa> cryptoBalances;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void setCryptoBalances(Set<CryptoBalanceJpa> cryptoBalances) {
        if (cryptoBalances != null && !cryptoBalances.isEmpty()) {
            cryptoBalances.forEach(cryptoBalanceJpa -> cryptoBalanceJpa.setCryptoAccount(this));
        }
        this.cryptoBalances = cryptoBalances;
    }
}
