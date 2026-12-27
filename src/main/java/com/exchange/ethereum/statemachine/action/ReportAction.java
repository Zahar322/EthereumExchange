package com.exchange.ethereum.statemachine.action;

import com.exchange.ethereum.domain.model.User;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.ReportResult;
import com.exchange.ethereum.domain.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;

import static com.exchange.ethereum.config.ExchangeStateMachineConfig.RESULT;
import static com.exchange.ethereum.config.ExchangeStateMachineConfig.USER;

@Slf4j
@RequiredArgsConstructor
public class ReportAction implements Action<UserState, EventType> {

    private final ReportService reportService;

    @Override
    public void execute(StateContext<UserState, EventType> context) {
        User user = (User) context.getExtendedState().getVariables().get(USER);
        log.info("build report for user {}", user.getTelegramId());
        ReportService.ReportData report = reportService.buildReport(user);
        context.getExtendedState().getVariables().put(RESULT,
                new ReportResult(report.getMessage(), report.getActiveDeals()));
    }
}
