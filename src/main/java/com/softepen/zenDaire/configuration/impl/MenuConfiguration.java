package com.softepen.zenDaire.configuration.impl;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.configuration.NConfiguration;

public class MenuConfiguration extends NConfiguration {

    public MenuConfiguration() {
        super(ZenDaire.getInstance(), "menu.yml");
    }
}
