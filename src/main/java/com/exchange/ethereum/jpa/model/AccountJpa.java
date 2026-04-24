package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class AccountJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private Set<CryptoCurrencyAccountJpa> cryptoCurrencyAccounts;
    @OneToOne
    @JoinColumn(name = "user_id")
    private UserJpa user;
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private Set<AccountDetailJpa> accountDetails;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void setCryptoCurrencyAccounts(Set<CryptoCurrencyAccountJpa> cryptoCurrencyAccounts) {
        if (cryptoCurrencyAccounts != null && !cryptoCurrencyAccounts.isEmpty()) {
            cryptoCurrencyAccounts.forEach(cryptoCurrencyAccountJpa -> cryptoCurrencyAccountJpa.setAccount(this));
        }
        this.cryptoCurrencyAccounts = cryptoCurrencyAccounts;
    }

    public void setAccountDetails(Set<AccountDetailJpa> accountDetails) {
        if (accountDetails != null && !accountDetails.isEmpty()) {
            accountDetails.forEach(accountDetailJpa -> accountDetailJpa.setAccount(this));
        }
        this.accountDetails = accountDetails;
    }
}
