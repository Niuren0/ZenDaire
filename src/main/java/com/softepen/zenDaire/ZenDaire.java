package com.softepen.zenDaire;

import com.softepen.zenDaire.command.*;
import com.softepen.zenDaire.integration.PlaceholderIntegration;
import com.softepen.zenDaire.listener.*;
import com.softepen.zenDaire.manager.*;
import fr.mrmicky.fastinv.FastInvManager;
import lombok.Getter;
import net.luckperms.api.LuckPerms;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class ZenDaire extends JavaPlugin {

    //Managers
    @Getter
    private ConfigurationManager configurationManager;
    @Getter
    private ArenaManager arenaManager;
    @Getter
    private WorldManager worldManager;
    @Getter
    private CacheManager cacheManager;
    @Getter
    private ShopManager shopManager;
    @Getter
    private static ZenDaire instance;
    @Getter
    private LuckPerms luckPerms;
    @Getter
    private Economy economy = null;

    public static HashMap<UUID, Boolean> teamChatMap = new HashMap<>();

    public static HashMap<UUID, UUID> lastPusherMap = new HashMap<>();

    public static final Set<UUID> recentlyDied = new HashSet<>();

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveConfig();

        FastInvManager.register(this);

        configurationManager = new ConfigurationManager();
        configurationManager.loadConfigurations();

        worldManager = new WorldManager();

        cacheManager = new CacheManager(this);
        cacheManager.loadPhaseDurations();
        cacheManager.loadSounds();
        cacheManager.loadLobbyLocation();
        cacheManager.loadLootItems();
        cacheManager.loadSpecialItems();
        cacheManager.loadTeamSelectItem();
        cacheManager.loadShulkerBoxes();

        shopManager = new ShopManager();
        shopManager.loadItems();

        arenaManager = new ArenaManager();
        arenaManager.loadArenas();

        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new EggThrowListener(), this);
        getServer().getPluginManager().registerEvents(new GameListener(), this);
        getServer().getPluginManager().registerEvents(new JoinListener(), this);
        getServer().getPluginManager().registerEvents(new JumpPadListener(), this);
        getServer().getPluginManager().registerEvents(new SnowballThrowListener(), this);
        getServer().getPluginManager().registerEvents(new SpecialItemsListener(), this);
        getServer().getPluginManager().registerEvents(new TeamSelectListener(), this);

        Objects.requireNonNull(getCommand("daire")).setExecutor(new CommandSelect());
        Objects.requireNonNull(getCommand("zendaire")).setExecutor(new CommandAdmin());
        Objects.requireNonNull(getCommand("join")).setExecutor(new CommandJoin());
        Objects.requireNonNull(getCommand("leave")).setExecutor(new CommandLeave());
        Objects.requireNonNull(getCommand("shop")).setExecutor(new CommandShop());
        Objects.requireNonNull(getCommand("support")).setExecutor(new CommandSupport());
        Objects.requireNonNull(getCommand("teamchat")).setExecutor(new CommandTeamChat());

        if(getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderIntegration().register();
        }

        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            luckPerms = provider.getProvider();
        }

        if (!setupEconomy() ) {
            getLogger().severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
        }

    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return true;
    }

    @Override
    public void onDisable() {

        arenaManager.deleteArenas();
        configurationManager.saveConfigurations();
    }

}
