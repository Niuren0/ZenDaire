package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.gui.GuiTeamSelect;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.manager.CacheManager;
import com.softepen.zenDaire.model.GameArena;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class TeamSelectListener implements Listener {

    private final CacheManager cacheManager;
    private final ArenaManager arenaManager;

    public TeamSelectListener() {
        ZenDaire main = ZenDaire.getInstance();
        this.cacheManager = main.getCacheManager();
        this.arenaManager = main.getArenaManager();
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e){
        if(e.getDamager() instanceof Player attacker){

            GameArena arena = arenaManager.getArenaById(attacker.getWorld().getName());
            if (arena != null && arena.isPreventPvp()) {
                e.setCancelled(true);
                return;
            }

            if(e.getEntity() instanceof Player victim){
                if(cacheManager.getTeamSelectCache().containsKey(attacker.getUniqueId()) && cacheManager.getTeamSelectCache().containsKey(victim.getUniqueId())) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e){
        if(cacheManager.getTeamSelectCache().containsKey(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e){
        if(e.getBlock().getType().equals(cacheManager.getTeamSelectItem().getType())) {
            e.setCancelled(true);
        }
        if(cacheManager.getTeamSelectCache().containsKey(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent e){
        Player p = e.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        if(e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if(!item.isSimilar(cacheManager.getTeamSelectItem())) return;

        if(!arenaManager.isInArena(p)) {
            e.setCancelled(true);
            return;
        }
        new GuiTeamSelect(arenaManager.getPlayerGame(p)).open(p);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e){
        Player p = e.getPlayer();
        if(cacheManager.getTeamSelectCache().containsKey(p.getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        Player p = e.getPlayer();
        cacheManager.getTeamSelectCache().remove(p.getUniqueId());
    }

}
