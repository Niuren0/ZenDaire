package com.softepen.zenDaire.gui;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameTeam;
import com.softepen.zenDaire.util.ColorUtil;
import com.softepen.zenDaire.util.ItemUtil;
import fr.mrmicky.fastinv.FastInv;
import fr.mrmicky.fastinv.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GuiTeamSelect extends FastInv {

    private final Sound menuClickSound = Sound.valueOf(ZenDaire.getInstance().getCacheManager().getSounds().get("MENU_CLICK"));

    public GuiTeamSelect(GameArena arena) {
        super(
                ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getInt("gui.team-select.size", 54),
                ColorUtil.hexColor(ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getString("gui.team-select.title", "&aArena Seç"))
        );

        Configuration config = ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration();
        ConfigurationSection teamSelectSection = config.getConfigurationSection("gui.team-select");

        if (teamSelectSection == null) {
            ZenDaire.getInstance().getLogger().warning("gui.team-select sectionu bulunamadı!");
            return;
        }

        ArenaManager arenaManager = ZenDaire.getInstance().getArenaManager();
        for (GameTeam team : arena.getTeams()) {
            if (team == null) continue;

            List<String> lore = new ArrayList<>();
            for(String line : teamSelectSection.getStringList("team-item.lore")){
                line = line.replaceAll("%current%", team.getPlayers().size()+"").replaceAll("%max%", arenaManager.getMaxPlayerPerTeam(arena)+"");
                List<String> playerNames = team.getPlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList());

                line = line.replaceAll("%players%", String.join(", ", playerNames));
                lore.add(ChatColor.translateAlternateColorCodes('&', line));
            }

            addItem(new ItemBuilder(team.getTeamBlock())
                    .name(ChatColor.translateAlternateColorCodes('&', team.getName()))
                    .lore(lore)
                    .build(), event -> {
                if (event.getWhoClicked() instanceof Player player) {
                    player.playSound(player.getLocation(), menuClickSound, 1f, 1f);

                    ItemUtil.clearInventoryExceptTeamSelect(player);
                    arenaManager.joinSpecificTeam(player, arena.getId(), team.getId());
                    ZenDaire.getInstance().getCacheManager().getTeamSelectCache().remove(player.getUniqueId());
                }
            });
        }
    }
}
