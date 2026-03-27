package com.exchange.ethereum.musor;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.vtb.omni.cc.fsm.guards.*;

@Service
@RequiredArgsConstructor
@Getter
public class FSMGuardRegister {
    private final StartInteractionGuard startInteractionGuard;
    private final FinishInteractionGuard finishInteractionGuard;
    private final HoldInteractionGuard holdInteractionGuard;
    private final SwitchInteractionGuard switchInteractionGuard;
    private final AttachToClientSessionGuard attachToClientSessionGuard;
    private final NoClientSessionsGuard noClientSessionsGuard;
}
