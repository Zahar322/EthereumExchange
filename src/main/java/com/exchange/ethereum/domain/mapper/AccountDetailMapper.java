package com.exchange.ethereum.domain.mapper;

import com.exchange.ethereum.api.model.AccountDetailApi;
import com.exchange.ethereum.api.model.BankAccountApi;
import com.exchange.ethereum.api.model.CreditCardApi;
import com.exchange.ethereum.domain.model.AccountDetail;
import com.exchange.ethereum.domain.model.BankAccount;
import com.exchange.ethereum.domain.model.CreditCard;
import com.exchange.ethereum.jpa.model.AccountDetailJpa;
import com.exchange.ethereum.jpa.model.BankAccountJpa;
import com.exchange.ethereum.jpa.model.CreditCardJpa;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

import java.util.Collection;
import java.util.List;

@Mapper(componentModel = "spring", subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface AccountDetailMapper {

    @SubclassMapping(source = CreditCardApi.class, target = CreditCard.class)
    @SubclassMapping(source = BankAccountApi.class, target = BankAccount.class)
    AccountDetail accountDetailApiToAccountDetails(AccountDetailApi accountDetail);

    @SubclassMapping(source = CreditCard.class, target = CreditCardJpa.class)
    @SubclassMapping(source = BankAccount.class, target = BankAccountJpa.class)
    AccountDetailJpa accountDetailToAccountDetailsJpa(AccountDetail accountDetail);

    @SubclassMapping(source = CreditCardJpa.class, target = CreditCard.class)
    @SubclassMapping(source = BankAccountJpa.class, target = BankAccount.class)
    AccountDetail accountDetailToAccountDetailsJpa(AccountDetailJpa accountDetail);

    @SubclassMapping(source = CreditCard.class, target = CreditCardApi.class)
    @SubclassMapping(source = BankAccount.class, target = BankAccountApi.class)
    AccountDetailApi accountDetailToAccountDetailsApi(AccountDetail accountDetail);

    List<AccountDetail> accountDetailsJpaToAccountDetails(Collection<AccountDetailJpa> accountDetails);

}
