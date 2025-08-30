package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

public class SnowballThrowListener implements Listener {

    @EventHandler
    public void onThrow(ProjectileHitEvent e) {
        if(e.getEntity() instanceof Snowball snowball) {
            if(snowball.getShooter() != null && snowball.getShooter() instanceof Player player) {

                ArenaManager arenaManager = ZenDaire.getInstance().getArenaManager();
                if(!arenaManager.isInArena(player)) return;

                if(e.getHitBlock() == null) return;

                Block block = e.getHitBlock();

                if(block.getType().name().contains("_CONCRETE")) block.setType(Material.WHITE_CONCRETE);
            }
        }
    }
}
