package com.softepen.zenDaire.configuration.impl;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.configuration.NConfiguration;

public class ShopConfiguration extends NConfiguration {
    public ShopConfiguration() {
        super(ZenDaire.getInstance(), "shop.yml");
    }
}
