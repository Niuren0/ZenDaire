package com.softepen.zenDaire.configuration.impl;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.configuration.NConfiguration;

public class WorldConfiguration extends NConfiguration {

    public WorldConfiguration() {
        super(ZenDaire.getInstance(), "worlds.yml");
    }
}
