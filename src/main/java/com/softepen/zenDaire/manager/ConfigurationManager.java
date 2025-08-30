package com.softepen.zenDaire.manager;

import com.softepen.zenDaire.configuration.NConfiguration;
import com.softepen.zenDaire.configuration.impl.LangConfiguration;
import com.softepen.zenDaire.configuration.impl.MenuConfiguration;
import com.softepen.zenDaire.configuration.impl.ShopConfiguration;
import com.softepen.zenDaire.configuration.impl.WorldConfiguration;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ConfigurationManager {

    private final List<NConfiguration> configurations = new ArrayList<>();

    private final WorldConfiguration worldConfiguration;
    private final MenuConfiguration menuConfiguration;
    private final LangConfiguration langConfiguration;
    private final ShopConfiguration shopConfiguration;

    public ConfigurationManager() {
        configurations.add(worldConfiguration = new WorldConfiguration());
        configurations.add(menuConfiguration = new MenuConfiguration());
        configurations.add(langConfiguration = new LangConfiguration());
        configurations.add(shopConfiguration = new ShopConfiguration());
    }

    public void loadConfigurations() {
        for (NConfiguration configuration : configurations) {
            configuration.loadConfiguration();
        }
    }

    public void saveConfigurations() {
        for (NConfiguration configuration : configurations) {
            configuration.saveConfiguration();
        }
    }

}
