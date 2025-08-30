package com.softepen.zenDaire.model;

import com.softepen.zenDaire.ZenDaire;
import lombok.Getter;

@Getter
public enum GamePhase {
    LOOT_PHASE(ZenDaire.getInstance().getConfig().getString("phase-name.loot-phase", "Ganimet Turu")),
    PHASE_ONE(ZenDaire.getInstance().getConfig().getString("phase-name.phase-one", "Tur 1")),
    PHASE_TWO(ZenDaire.getInstance().getConfig().getString("phase-name.phase-two", "Tur 2")),
    PHASE_THREE(ZenDaire.getInstance().getConfig().getString("phase-name.phase-three", "Tur 3")),
    FINAL_PHASE(ZenDaire.getInstance().getConfig().getString("phase-name.phase-final", "Final Turu")),
    NO_PHASE(ZenDaire.getInstance().getConfig().getString("phase-name.no-phase", ""));

    private final String displayName;

    GamePhase(String displayName) {
        this.displayName = displayName;
    }

}