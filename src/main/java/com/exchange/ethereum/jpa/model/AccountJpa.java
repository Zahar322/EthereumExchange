package com.exchange.ethereum.jpa.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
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

    public void setCryptoCurrencyAccounts(Set<CryptoCurrencyAccountJpa> cryptoCurrencyAccounts) {
        if (cryptoCurrencyAccounts != null && !cryptoCurrencyAccounts.isEmpty()) {
            cryptoCurrencyAccounts.forEach(cryptoCurrencyAccountJpa -> cryptoCurrencyAccountJpa.setAccount(this));
        }
        this.cryptoCurrencyAccounts = cryptoCurrencyAccounts;
    }
}
