package com.softepen.zenDaire.manager;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GamePhase;
import com.softepen.zenDaire.model.Loot;
import com.softepen.zenDaire.model.SpecialItem;
import com.softepen.zenDaire.util.ColorUtil;
import com.softepen.zenDaire.util.NLogger;
import fr.mrmicky.fastinv.ItemBuilder;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class CacheManager {

    private ZenDaire main;

    @Getter
    private final Map<GamePhase, List<Loot>> lootItems = new HashMap<>();

    @Getter
    private final List<SpecialItem> specialItems = new ArrayList<>();

    @Getter
    private HashMap<String, Integer> phaseDurations = new HashMap<>();

    @Getter
    private HashMap<String, String> sounds = new HashMap<>();

    @Getter
    private List<GameArena> activeArenas = new ArrayList<>();

    @Getter
    private HashMap<String, BukkitTask> activeArenaTasks = new HashMap<>();

    @Getter
    private HashMap<UUID, GameArena> teamSelectCache = new HashMap<>();

    @Getter
    private ItemStack teamSelectItem;

    @Getter
    private Location lobbyLocation;

    @Getter
    private int firstPlayerDelay;

    @Getter
    private int allPlayersDelay;

    @Getter
    private int shulkerDuration;

    @Getter
    private int startingDuration;

    @Getter
    private int pvpPreventDuration;

    @Getter
    private HashMap<GamePhase, Material> shulkerBlockTypes = new HashMap<>();

    @Getter
    private int spectatorDistanceLimit;

    public CacheManager(ZenDaire main){
        this.main = main;
    }

    public void loadSpecialItems() {
        Configuration config = main.getConfig();
        specialItems.clear();

        ConfigurationSection section = config.getConfigurationSection("special-items");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection itemSection = section.getConfigurationSection(key);
            if (itemSection == null) continue;

            String materialName = itemSection.getString("material");
            String effectName = itemSection.getString("effect");
            String name = itemSection.getString("name");
            String soundName = itemSection.getString("sound", "ENTITY_PLAYER_LEVELUP");

            if (materialName == null || effectName == null || name == null) continue;

            Material material;
            PotionEffectType effectType;
            Sound sound;

            try {
                material = Material.valueOf(materialName.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                NLogger.warn("Geçersiz material: " + materialName + " (" + key + ")");
                continue;
            }

            effectType = PotionEffectType.getByName(effectName.toUpperCase(Locale.ROOT));
            if (effectType == null) {
                NLogger.warn("Geçersiz efekt: " + effectName + " (" + key + ")");
                continue;
            }

            try {
                sound = Sound.valueOf(soundName.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                sound = Sound.ENTITY_PLAYER_LEVELUP;
                NLogger.warn("Geçersiz ses, varsayılan atanıyor: " + soundName + " (" + key + ")");
            }

            int duration = itemSection.getInt("duration", 5);
            int amplifier = itemSection.getInt("amplifier", 0);

            SpecialItem specialItem = new SpecialItem(material, effectType, duration, amplifier, name, sound);
            specialItems.add(specialItem);
        }
    }

    public void loadPhaseDurations(){
        Configuration config = main.getConfig();
        phaseDurations.clear();
        phaseDurations.put("LOOT_PHASE", config.getInt("phase-duration.phase-loot", 15));
        phaseDurations.put("PHASE_ONE", config.getInt("phase-duration.phase-1", 30));
        phaseDurations.put("PHASE_TWO", config.getInt("phase-duration.phase-2", 30));
        phaseDurations.put("PHASE_THREE", config.getInt("phase-duration.phase-3", 30));
        phaseDurations.put("FINAL_PHASE", config.getInt("phase-duration.phase-final", 120));
        firstPlayerDelay = config.getInt("player-duration.first-player", 5);
        allPlayersDelay = config.getInt("player-duration.all-players", 15);
        shulkerDuration = config.getInt("shulker-duration", 30);
        startingDuration = config.getInt("starting-duration", 30);
        pvpPreventDuration = config.getInt("pvp-prevent-duration", 8);
    }

    public void loadSounds(){
        Configuration config = main.getConfig();
        sounds.clear();
        sounds.put("LOOT_PHASE", config.getString("sounds.phase-change.loot-phase", "ENTITY_EXPERIENCE_ORB_PICKUP"));
        sounds.put("PHASE_ONE", config.getString("sounds.phase-change.phase-one", "ENTITY_PLAYER_LEVELUP"));
        sounds.put("PHASE_TWO", config.getString("sounds.phase-change.phase-two", "ENTITY_PLAYER_LEVELUP"));
        sounds.put("PHASE_THREE", config.getString("sounds.phase-change.phase-three", "ENTITY_PLAYER_LEVELUP"));
        sounds.put("FINAL_PHASE", config.getString("sounds.phase-change.phase-final", "ENTITY_ENDER_DRAGON_GROWL"));
        sounds.put("WIN", config.getString("sounds.win", "UI_TOAST_CHALLENGE_COMPLETE"));
        sounds.put("MENU_CLICK", config.getString("sounds.menu-click", "UI_BUTTON_CLICK"));
    }

    public void loadShulkerBoxes(){
        Configuration config = main.getConfig();
        shulkerBlockTypes.clear();
        shulkerBlockTypes.put(GamePhase.LOOT_PHASE, Material.valueOf(config.getString("shulker-colors.phase-loot", "SHULKER_BOX")));
        shulkerBlockTypes.put(GamePhase.PHASE_ONE, Material.valueOf(config.getString("shulker-colors.phase-1", "SHULKER_BOX")));
        shulkerBlockTypes.put(GamePhase.PHASE_TWO, Material.valueOf(config.getString("shulker-colors.phase-2", "SHULKER_BOX")));
        shulkerBlockTypes.put(GamePhase.PHASE_THREE, Material.valueOf(config.getString("shulker-colors.phase-3", "SHULKER_BOX")));
        shulkerBlockTypes.put(GamePhase.FINAL_PHASE, Material.valueOf(config.getString("shulker-colors.phase-final", "SHULKER_BOX")));
        spectatorDistanceLimit = config.getInt("spectator-distance-limit", 50);
    }

    public void loadLobbyLocation(){
        Configuration config = main.getConfig();
        World world = main.getServer().getWorld(config.getString("lobby-spawn.world"));
        if (world == null) {
            main.getLogger().warning("Lobby world not found: " + config.getString("lobby-spawn.world"));
            return;
        }
        double x = config.getDouble("lobby-spawn.x", 0);
        double y = config.getDouble("lobby-spawn.y", 0);
        double z = config.getDouble("lobby-spawn.z", 0);
        float yaw = (float) config.getDouble("lobby-spawn.yaw", 0);
        float pitch = (float) config.getDouble("lobby-spawn.pitch", 0);
        this.lobbyLocation = new Location(world, x, y, z, yaw, pitch);
    }

    public void loadLootItems(){
        lootItems.clear();
        Configuration config = main.getConfig();
        for(GamePhase phase : GamePhase.values()){
            ConfigurationSection section = config.getConfigurationSection("loots." + phase.name().toUpperCase());
            if(section == null) {
                if (phase != GamePhase.NO_PHASE) main.getLogger().warning("Loot section for " + phase.name() + " not found in config.");
                continue;
            }

            List<Loot> loots = new ArrayList<>();

            for(String key : section.getKeys(false)){
                ConfigurationSection itemSection = section.getConfigurationSection(key);
                if(itemSection == null) {
                    continue;
                }

                double chance = itemSection.getDouble("chance", 1.0);
                String type = itemSection.getString("type", "STONE");
                boolean hideEnchants = itemSection.getBoolean("hide-enchants", false);
                int remainingHits = itemSection.getInt("durability", -1);

                Material material = Material.getMaterial(type.toUpperCase());
                if(material == null) {
                    continue;
                }

                int amount = itemSection.getInt("amount", 1);
                ItemStack itemStack = new ItemStack(material, amount);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta == null) continue;

                if(itemSection.contains("name")){
                    String name = ColorUtil.hexColor(itemSection.getString("name", ""));
                    meta.setDisplayName(name);
                }
                if(itemSection.contains("lore")){
                    List<String> lore = new ArrayList<>();
                    for(String line : itemSection.getStringList("lore")){
                        lore.add(ColorUtil.hexColor(line));
                    }
                    meta.setLore(lore);
                }

                if(itemSection.contains("enchants")){
                    ConfigurationSection enchantsSection = itemSection.getConfigurationSection("enchants");
                    if (enchantsSection != null) {
                        for (String enchantKey : enchantsSection.getKeys(false)) {
                            String enchantName = enchantKey.toUpperCase();
                            int level = enchantsSection.getInt(enchantKey, 1);
                            try {
                                meta.addEnchant(Enchantment.getByName(enchantName), level, true);
                            } catch (Exception e) {
                                main.getLogger().warning("Invalid enchantment: " + enchantName);
                            }
                        }
                    }
                }

                if (hideEnchants) {
                    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                }

                if (remainingHits > 0 && meta instanceof Damageable damageable) {
                    int max = material.getMaxDurability();
                    int damage = Math.max(0, max - remainingHits);
                    damageable.setDamage(damage);
                }

                itemStack.setItemMeta(meta);

                Loot loot = new Loot(itemStack, key, chance);
                loots.add(loot);
            }

            lootItems.put(phase, loots);
        }
    }

    public void loadTeamSelectItem() {
        Configuration config = ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration();
        ConfigurationSection teamSelectSection = config.getConfigurationSection("gui.team-select");

        if (teamSelectSection == null) {
            ZenDaire.getInstance().getLogger().warning("gui.team-select sectionu bulunamadı!");
            return;
        }

        String itemType = teamSelectSection.getString("team-select-item.type", "BARREL").toUpperCase();
        Material material = Material.getMaterial(itemType);
        if (material == null) {
            main.getLogger().warning("Invalid material for team select item: " + itemType);
            return;
        }

        String itemName = ColorUtil.hexColor(teamSelectSection.getString("team-select-item.name", "&aTakım Seç"));
        List<String> itemLore = ColorUtil.getColoredList(teamSelectSection.getStringList("team-select-item.lore"));

        ItemBuilder itemBuilder = new ItemBuilder(material)
                .name(itemName)
                .lore(itemLore);

        this.teamSelectItem = itemBuilder.build();
    }


}
