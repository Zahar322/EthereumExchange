package com.exchange.ethereum.musor;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import ru.vtb.omni.cc.operator.model.OperatorSession;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;
import ru.vtb.omni.cc.fsm.SessionFSM;

@Log4j2
@RequiredArgsConstructor
public abstract class AbstractOperatorSessionAction implements Action<OperatorState, SessionEventType> {
    @Override
    public void execute(StateContext<OperatorState, SessionEventType> context) {
        var hasError = context.getExtendedState().get(SessionFSM.HAS_ERROR_KEY, Boolean.class);
        if(hasError != null && hasError) return;

        var session = context.getExtendedState().get(SessionFSM.OPERATOR_SESSION_KEY, OperatorSession.class);
        if(session == null) return;

        doExecute(session, context);
    }

    protected abstract void doExecute(OperatorSession session, StateContext<OperatorState, SessionEventType> context);
}
