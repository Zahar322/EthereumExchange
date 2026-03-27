package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import ru.vtb.omni.cc.microfrontend.service.MicroFrontendConfigService;
import ru.vtb.omni.cc.operator.model.*;
import ru.vtb.omni.cc.fsm.SessionFSM;

@Log4j2
@RequiredArgsConstructor
public class InitAction implements Action<OperatorState, SessionEventType> {
    private final MicroFrontendConfigService microFrontendConfigService;

    @Override
    public void execute(StateContext<OperatorState, SessionEventType> context) {
        var session = context.getExtendedState().get(SessionFSM.OPERATOR_SESSION_KEY, OperatorSession.class);
        if (session == null) {
            log.warn("Could not find operator session in the machine extended state. Context: {}", context);
            return;
        }
        log.debug("Initialize session {}", session);
        session.setState(context.getTarget().getId());

        var role = session.getRole();
        log.debug("Set interaction plugin and CTI plugin for role {}", role);
        microFrontendConfigService.getInteractionMicroFrontendByRole(role).ifPresent(
                microFrontend -> session.setInteractionMicroFrontend(commonMicroFrontend(microFrontend.getCode()))
        );
        microFrontendConfigService.getCTIMicroFrontendByRole(role).ifPresent(
                microFrontend -> session.setCtiMicroFrontend(commonMicroFrontend(microFrontend.getCode()))
        );
    }

    private MicroFrontend commonMicroFrontend(String code) {
        var microFrontend = new CommonMicroFrontend();
        microFrontend.setCode(code);
        microFrontend.setActive(true);
        return microFrontend;
    }
}
