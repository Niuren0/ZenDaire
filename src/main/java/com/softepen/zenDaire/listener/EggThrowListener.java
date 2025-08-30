package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.model.GameTeam;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;

public class EggThrowListener implements Listener {

    @EventHandler
    public void onThrow(ProjectileHitEvent e){
        if(e.getEntity() instanceof Egg egg) {
            if(egg.getShooter() != null && egg.getShooter() instanceof Player player) {

                ArenaManager arenaManager = ZenDaire.getInstance().getArenaManager();
                if(!arenaManager.isInArena(player)) return;

                if(e.getHitBlock() == null) return;

                Block block = e.getHitBlock();

                if(block.getType().name().contains("_CONCRETE")){
                    GameTeam team = arenaManager.getPlayerTeam(player.getUniqueId());

                    for (GameTeam arenaTeam : arenaManager.getPlayerArena(player).getTeams()) {
                        Location spawnLoc = arenaTeam.getSpawnLocation();
                        Location hitBlockLoc = block.getLocation();
                        Location offsetLoc = hitBlockLoc.clone().add(1, 10, 1);

                        if (
                                spawnLoc.getBlockX() == offsetLoc.getBlockX() &&
                                spawnLoc.getBlockY() == offsetLoc.getBlockY() &&
                                spawnLoc.getBlockZ() == offsetLoc.getBlockZ()
                        ) {

                            return;
                        }
                    }

                    block.setType(team.getTeamBlock());
                }
            }
        }
    }

    @EventHandler
    public void onEggThrow(PlayerEggThrowEvent event) {
        event.setHatching(false);
    }
}
