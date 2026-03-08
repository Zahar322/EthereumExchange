package com.exchange.ethereum.domain.model.contract;

import com.exchange.ethereum.contracts.ERC20;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class ERC20Wrapper {

    private ERC20 token;
    private BigDecimal decimals;
}
