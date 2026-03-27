package com.exchange.ethereum.musor;

import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import ru.vtb.omni.cc.fsm.SessionFSM;
import ru.vtb.omni.cc.operator.model.OperatorSession;
import ru.vtb.omni.cc.operator.model.OperatorState;
import ru.vtb.omni.cc.operator.model.SessionEventType;

/**
 * Добавляет OperatorSession в вызов метода гарда
 */
public abstract class AbstractOperatorSessionGuard implements Guard<OperatorState, SessionEventType> {
    @Override
    public boolean evaluate(StateContext<OperatorState, SessionEventType> context) {
        var session = context.getExtendedState().get(SessionFSM.OPERATOR_SESSION_KEY, OperatorSession.class);
        return doEvaluate(session, context);
    }

    protected abstract boolean doEvaluate(OperatorSession session, StateContext<OperatorState, SessionEventType> context);
}
