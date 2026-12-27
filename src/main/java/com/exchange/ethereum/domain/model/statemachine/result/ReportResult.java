package com.exchange.ethereum.domain.model.statemachine.result;

import com.exchange.ethereum.api.model.DealApi;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.REPORT;

@Getter
@Setter
@NoArgsConstructor
public class ReportResult extends Result {

    private String message;
    private List<DealApi> activeDeals;

    public ReportResult(String message, List<DealApi> activeDeals) {
        this.message = message;
        this.activeDeals = activeDeals;
    }

    @Override
    public ResultType getResultType() {
        return REPORT;
    }
}
