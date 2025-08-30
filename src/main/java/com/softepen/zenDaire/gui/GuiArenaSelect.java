package com.softepen.zenDaire.gui;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.util.ColorUtil;
import com.softepen.zenDaire.util.LangUtil;
import fr.mrmicky.fastinv.FastInv;
import fr.mrmicky.fastinv.ItemBuilder;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class GuiArenaSelect extends FastInv {

    private final Sound menuClickSound = Sound.valueOf(ZenDaire.getInstance().getCacheManager().getSounds().get("MENU_CLICK"));

    public GuiArenaSelect() {
        super(
                ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getInt("gui.arena-select.size", 54),
                ColorUtil.hexColor(ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getString("gui.arena-select.title", "&aArena Seç"))
        );

        Configuration config = ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration();
        ConfigurationSection arenaSelectSection = config.getConfigurationSection("gui.arena-select");

        if (arenaSelectSection == null) {
            ZenDaire.getInstance().getLogger().warning("gui.arena-select sectionu bulunamadı!");
            return;
        }

        if (arenaSelectSection.isConfigurationSection("filler")) {
            ConfigurationSection fillerSection = arenaSelectSection.getConfigurationSection("filler");

            Material fillerMaterial = Material.valueOf(fillerSection.getString("type", "ORANGE_STAINED_GLASS_PANE"));
            String fillerName = ColorUtil.hexColor(fillerSection.getString("name", " "));

            for (int slot : fillerSection.getIntegerList("slots")) {
                ItemStack filler = new ItemBuilder(fillerMaterial).name(fillerName).build();
                setItem(slot, filler);
            }
        }

        int startedArenasInfo = config.getInt("gui.arena-select.started-arenas-info.slot");
        int availableArenasInfo = config.getInt("gui.arena-select.available-arenas-info.slot");
        int creatingArenasInfo = config.getInt("gui.arena-select.creating-arenas-info.slot");

        Material startedArenasInfoMaterial = Material.valueOf(config.getString("gui.arena-select.started-arenas-info.type", "PAPER"));
        Material availableArenasInfoMaterial = Material.valueOf(config.getString("gui.arena-select.available-arenas-info.type", "PAPER"));
        Material creatingArenasInfoMaterial = Material.valueOf(config.getString("gui.arena-select.creating-arenas-info.type", "PAPER"));

        String startedArenasInfoName = config.getString("gui.arena-select.started-arenas-info.name");
        String availableArenasInfoName = config.getString("gui.arena-select.available-arenas-info.name");
        String creatingArenasInfoName = config.getString("gui.arena-select.creating-arenas-info.name");

        List<String> startedArenasInfoLore = config.getStringList("gui.arena-select.started-arenas-info.lore");
        List<String> availableArenasInfoLore = config.getStringList("gui.arena-select.available-arenas-info.lore");
        List<String> creatingArenasInfoLore = config.getStringList("gui.arena-select.creating-arenas-info.lore");

        ItemStack startedArenasInfoItem = new ItemBuilder(startedArenasInfoMaterial).name(ColorUtil.hexColor(startedArenasInfoName)).lore(ColorUtil.getColoredList(startedArenasInfoLore)).build();
        ItemStack availableArenasInfoItem = new ItemBuilder(availableArenasInfoMaterial).name(ColorUtil.hexColor(availableArenasInfoName)).lore(ColorUtil.getColoredList(availableArenasInfoLore)).build();
        ItemStack creatingArenasInfoItem = new ItemBuilder(creatingArenasInfoMaterial).name(ColorUtil.hexColor(creatingArenasInfoName)).lore(ColorUtil.getColoredList(creatingArenasInfoLore)).build();

        setItem(startedArenasInfo, startedArenasInfoItem);
        setItem(availableArenasInfo, availableArenasInfoItem);
        setItem(creatingArenasInfo, creatingArenasInfoItem);

        List<Integer> allSlots = config.getIntegerList("gui.arena-select.arena-slots");

        ConfigurationSection availableSection = config.getConfigurationSection("gui.arena-select.available-arenas");
        ConfigurationSection startedSection = config.getConfigurationSection("gui.arena-select.started-arenas");
        ConfigurationSection creatingSection = config.getConfigurationSection("gui.arena-select.creating-arenas");

        List<GameArena> arenas = new ArrayList<>(ZenDaire.getInstance().getArenaManager().getArenas().values());

        arenas.sort(Comparator.comparingInt(arena -> {
            String numberPart = arena.getDisplayName().replaceAll("\\D+", "");
            try {
                return Integer.parseInt(numberPart);
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }));

        Map<Integer, GameArena> arenaMap = new HashMap<>();
        int maxArenaNumber = 0;

        for (GameArena arena : arenas) {
            String numberPart = arena.getDisplayName().replaceAll("\\D+", "");
            try {
                int number = Integer.parseInt(numberPart);
                arenaMap.put(number, arena);
                if (number > maxArenaNumber) maxArenaNumber = number;
            } catch (NumberFormatException ignored) {}
        }

        int index = 0;
        for (int i = 1; i <= maxArenaNumber && index < allSlots.size(); i++) {
            int slot = allSlots.get(index++);
            if (arenaMap.containsKey(i)) {
                GameArena arena = arenaMap.get(i);
                ConfigurationSection section = arena.getState() == GameState.PLAYING ? startedSection : availableSection;

                int amount;
                amount = arena.getState() == GameState.WAITING || arena.getState() == GameState.STARTING ? arena.getWorld().getPlayers().size() : arena.getCurrentPlayers();
                amount = amount == 0 ? 1 : amount;

                Material material;
                try {
                    material = Material.valueOf(section.getString("type", "STONE").toUpperCase());
                } catch (IllegalArgumentException e) {
                    material = Material.STONE;
                }

                ItemStack arenaItem = new ItemBuilder(material)
                        .name(ColorUtil.hexColor(section.getString("name", "&a%arena%").replace("%arena%", arena.getDisplayName())))
                        .lore(ColorUtil.getColoredList(section.getStringList("lore"),
                                "%players%", String.valueOf(arena.getCurrentPlayers()),
                                "%max_players%", String.valueOf(arena.getMaxPlayers()),
                                "%phase%", arena.getPhase().getDisplayName()))
                        .amount(amount)
                        .build();

                setItem(slot, arenaItem, event -> {
                    if (event.getWhoClicked() instanceof Player player) {

                        player.playSound(player.getLocation(), menuClickSound, 1f, 1f);

                        if (arena.getState() == GameState.PLAYING) {
                            player.teleport(arena.getMainLocation());
                            new BukkitRunnable() {
                                @Override
                                public void run() {
                                    player.setGameMode(GameMode.SPECTATOR);
                                }
                            }.runTaskLater(ZenDaire.getInstance(), 5);
                            return;
                        }
                        if (arena.getState() == GameState.WAITING || arena.getState() == GameState.STARTING) {
                            if (arena.getCurrentPlayers() >= arena.getMaxPlayers()) {
                                player.sendMessage(LangUtil.getMessage("arena.arena-full"));
                                return;

                            }
                            player.teleport(new Location(arena.getWorld(), 0, 250, 0));
                            player.getInventory().addItem(ZenDaire.getInstance().getCacheManager().getTeamSelectItem());
                            ZenDaire.getInstance().getCacheManager().getTeamSelectCache().put(player.getUniqueId(), arena);
                            ZenDaire.getInstance().getArenaManager().joinArena(player, arena);
                        }
                    }
                });
            } else if (creatingSection != null) {
                Material creatingMaterial;
                try {
                    creatingMaterial = Material.valueOf(creatingSection.getString("type", "GRAY_STAINED_GLASS_PANE").toUpperCase());
                } catch (IllegalArgumentException e) {
                    creatingMaterial = Material.GRAY_STAINED_GLASS_PANE;
                }

                ItemStack creatingItem = new ItemBuilder(creatingMaterial)
                        .name(ColorUtil.hexColor(creatingSection.getString("name", "&7Arena hazırlanıyor...").replace("%number%", String.valueOf(i))))
                        .lore(ColorUtil.getColoredList(creatingSection.getStringList("lore")))
                        .build();

                setItem(slot, creatingItem);
            }
        }
    }
}
