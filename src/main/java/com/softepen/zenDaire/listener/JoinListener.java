package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        Player player = e.getPlayer();

        player.setGameMode(GameMode.SURVIVAL);
        e.getPlayer().teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
    }
}
