package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameTeam;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {
    @EventHandler
    public void onChat (AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        boolean isTeamChatEnabled = ZenDaire.teamChatMap.getOrDefault(player.getUniqueId(), false);
        if (!isTeamChatEnabled) return;

        ArenaManager arenaManager = ZenDaire.getInstance().getArenaManager();

        GameArena arena = arenaManager.getPlayerArena(player);
        if (arena == null) return;

        GameTeam team = arenaManager.getPlayerTeam(player);
        if (team == null) return;

        event.setCancelled(true);

        String message = LangUtil.getMessage("team.team-chat-format")
                .replace("%team%", team.getName())
                .replace("%player%", player.getName())
                .replace("%message%", event.getMessage());

        for (Player teamMember : team.getPlayers()) {
            teamMember.sendMessage(message);
        }
    }
}
