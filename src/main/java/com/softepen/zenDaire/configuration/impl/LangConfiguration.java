package com.softepen.zenDaire.configuration.impl;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.configuration.NConfiguration;

public class LangConfiguration extends NConfiguration {

    public LangConfiguration() {
        super(ZenDaire.getInstance(), "lang.yml");
    }
}
