package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.manager.CacheManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GamePhase;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.model.GameTeam;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

import static com.softepen.zenDaire.util.GroupUtil.*;

public class GameListener implements Listener {

    private final ArenaManager arenaManager;
    private final CacheManager cacheManager;

    public GameListener() {
        this.arenaManager = ZenDaire.getInstance().getArenaManager();
        this.cacheManager = ZenDaire.getInstance().getCacheManager();
    }

    @EventHandler
    public void onSpectatorMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!arenaManager.isInArena(player)) return;

        GameArena arena = arenaManager.getPlayerGame(player);
        if (arena == null) return;

        if (player.getGameMode() != GameMode.SPECTATOR) return;
        if (arena.getPhase() == GamePhase.NO_PHASE) player.setGameMode(GameMode.SURVIVAL);

        if (event.getFrom().getX() == event.getTo().getX() &&
                event.getFrom().getZ() == event.getTo().getZ() &&
                event.getFrom().getY() == event.getTo().getY()) {
            return;
        }

        Location arenaCenter = arena.getMainLocation();
        Location targetLoc = event.getTo();

        int maxDistance = cacheManager.getSpectatorDistanceLimit();

        if (targetLoc.distance(arenaCenter) > maxDistance) {
            player.teleport(arenaCenter);
            player.sendMessage(LangUtil.getMessage("spectator-distance-limit"));
        }
    }


    @EventHandler
    public void onMove(PlayerMoveEvent event){
        Player player = event.getPlayer();
        if(!arenaManager.isInArena(player)) return;

        GameArena game = arenaManager.getPlayerGame(player);
        if (game == null) return;

        if(game.getState() != GameState.PLAYING) return;

        if(player.getGameMode() == GameMode.SPECTATOR) return;

        GameArena arena = arenaManager.getPlayerArena(player);

        WorldBorder border = player.getWorld().getWorldBorder();
        Location loc = player.getLocation();
        if (!border.isInside(loc.clone())) {
            player.teleport(arena.getMainLocation());
        }

        if (!isOnGround(player)) return;

        if (!isUnderBlockSafe(player)) {
            UUID pusherId = ZenDaire.lastPusherMap.remove(player.getUniqueId());

            String message;
            if (pusherId != null) {
                Player pusher = Bukkit.getPlayer(pusherId);
                if (pusher != null && pusher.isOnline()) {
                    message = LangUtil.getMessage("eliminated.eliminated-kicked-to-wrong-block")
                            .replace("%player%", player.getName())
                            .replace("%attacker%", pusher.getName());
                } else {
                    message = LangUtil.getMessage("eliminated.eliminated-step-on-wrong-block")
                            .replace("%player%", player.getName());
                }
            } else {
                message = LangUtil.getMessage("eliminated.eliminated-step-on-wrong-block")
                        .replace("%player%", player.getName());
            }

            arena.broadcastMessage(message);
            player.setHealth(0.0);
            arenaManager.eliminatePlayer(player);
        }

    }

    private boolean isOnGround(Player player) {
        Location loc = player.getLocation();
        Block blockBelow = loc.clone().subtract(0, 0.1, 0).getBlock();

        return blockBelow.getType().isSolid();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event){
        Player player = event.getEntity();
        if(!arenaManager.isInArena(player)) return;
        event.setDroppedExp(0);

        GameArena arena = arenaManager.getPlayerArena(player);

        if (player.getKiller() != null) {
            String group = getPlayerGroup(player.getKiller(), "kill");
            List<String> killCommands = getGroupCommands(group, "kill");
            arena.broadcastMessage(LangUtil.getMessage("eliminated.eliminated-death").replace("%attacker%", player.getKiller().getName()).replace("%victim%", player.getName()).replace("%players%", arena.getCurrentPlayers()+""));
            for(String s : killCommands) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s.replace("%attacker%", player.getKiller().getName()).replace("%victim%", player.getName()));
            }
        }

        arenaManager.eliminatePlayer(player);
        new BukkitRunnable(){
            @Override
            public void run() {
                if(player.isOnline()){
                    player.getInventory().clear();
                    player.teleport(new Location(arena.getWorld(), -21, 70, -22));
                }
            }
        }.runTaskLater(ZenDaire.getInstance(), 30L);


        ZenDaire.recentlyDied.add(player.getUniqueId());
        Bukkit.getScheduler().runTaskLater(ZenDaire.getInstance(), () -> {
            ZenDaire.recentlyDied.remove(player.getUniqueId());
        }, 60L);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e){
        Player player = e.getPlayer();
        if (!arenaManager.isInArena(player)) return;

        GameArena arena = arenaManager.getPlayerGame(player);
        if (arena.getState() != GameState.PLAYING) return;

        Block block = e.getBlockPlaced();
        Material type = block.getType();

        Configuration config = ZenDaire.getInstance().getConfig();
        int minY = config.getInt("block-events.place.min-y");
        int maxY = config.getInt("block-events.place.max-y");
        List<String> blacklistName = config.getStringList("block-events.place.blacklist-name");
        List<String> blacklistType = config.getStringList("block-events.place.blacklist-type");

        int blockY = e.getBlock().getY();

        if (blockY > maxY || blockY < minY) {
            e.setCancelled(true);
            return;
        }

        if (blacklistName.contains(type.name())) {
            e.setCancelled(true);
            return;
        }

        for (String typePart : blacklistType) {
            if (type.name().endsWith("_" + typePart) || type.name().equals(typePart)) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e){
        ItemStack item = e.getItem();
        if (item == null) return;
        Material material = item.getType();
        if (material.isEdible()) return;

        Player p =  e.getPlayer();

        if(!arenaManager.isInArena(p)) return;

        Configuration config = ZenDaire.getInstance().getConfig();
        int minY = config.getInt("block-events.interact.min-y");
        int maxY = config.getInt("block-events.interact.max-y");

        int blockY = p.getLocation().getBlockY();

        if(blockY > maxY || blockY < minY){
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e){
        Player player = e.getPlayer();
        if(!arenaManager.isInArena(player)) return;

        GameArena arena = arenaManager.getPlayerGame(player);
        if(arena.getState() != GameState.PLAYING) return;

        Block block = e.getBlock();
        Material type = block.getType();

        Configuration config = ZenDaire.getInstance().getConfig();
        int minY = config.getInt("block-events.break.min-y");
        int maxY = config.getInt("block-events.break.max-y");
        List<String> blacklistName = config.getStringList("block-events.break.blacklist-name");
        List<String> blacklistType = config.getStringList("block-events.break.blacklist-type");

        int blockY = block.getY();

        if(blockY > maxY || blockY < minY){
            e.setCancelled(true);
            return;
        }

        if (blacklistName.contains(type.name())) {
            e.setCancelled(true);
            return;
        }

        for (String typePart : blacklistType) {
            if (type.name().endsWith("_" + typePart) || type.name().equals(typePart)) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent e){
        if(!(e.getDamager() instanceof Player attacker)) return;
        if(!(e.getEntity() instanceof Player victim)) return;
        if(!arenaManager.isInArena(attacker) || !arenaManager.isInArena(victim)) return;

        GameArena arena = arenaManager.getPlayerGame(attacker);
        if (arena.isPreventPvp()) {
            e.setCancelled(true);
            return;
        }

        if(arena.getState() == GameState.WAITING) e.setCancelled(true);
        if(arena.getPhase() == GamePhase.NO_PHASE) e.setCancelled(true);

        if(arena.getState() != GameState.PLAYING) return;

        GameTeam teamAttacker = arenaManager.getPlayerTeam(attacker);
        GameTeam teamVictim = arenaManager.getPlayerTeam(victim);

        if(teamAttacker == null || teamVictim == null) return;

        if(teamVictim == teamAttacker){
            if(arena.getPhase() != GamePhase.FINAL_PHASE){
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPush(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player target)) return;

        GameArena arena = arenaManager.getArenaById(target.getWorld().getName());
        if (arena != null && arena.isPreventPvp()) {
            event.setCancelled(true);
            return;
        }

        Player attacker = null;

        if (event.getDamager() instanceof Arrow arrow) {
            if (arrow.getShooter() instanceof Player) {
                attacker = (Player) arrow.getShooter();
            }
        } else if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        } else return;

        if (attacker == null) return;

        ZenDaire.lastPusherMap.put(target.getUniqueId(), attacker.getUniqueId());

        Bukkit.getScheduler().runTaskLater(ZenDaire.getInstance(), () -> {
            ZenDaire.lastPusherMap.remove(target.getUniqueId());
        }, 40L);
    }

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;

        GameArena arena = arenaManager.getArenaById(victim.getWorld().getName());
        if (arena != null && arena.isPreventPvp()) {
            event.setCancelled(true);
            return;
        }

        if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player shooter) {
                GameTeam victimTeam = arenaManager.getPlayerTeam(victim);
                GameTeam shooterTeam = arenaManager.getPlayerTeam(shooter);

                if (victimTeam != null && victimTeam.equals(shooterTeam)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e){
        Player player = e.getPlayer();
        player.teleport(cacheManager.getLobbyLocation());
        player.getInventory().clear();
        player.setExp(0);
        player.setLevel(0);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        Player player = e.getPlayer();
        ZenDaire.getInstance().getArenaManager().leaveArena(player);
        ZenDaire.getInstance().getArenaManager().getPlayerArenaMap().remove(player.getUniqueId());
        ZenDaire.getInstance().getArenaManager().getPlayerTeamMap().remove(player.getUniqueId());
        ZenDaire.getInstance().getCacheManager().getTeamSelectCache().remove(player.getUniqueId());
        player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
        player.getInventory().clear();
    }

    private boolean isUnderBlockSafe(Player player) {
        for(int i = 0; i < 10; i++) {
            Block blockUnder = player.getLocation().clone().subtract(0, i, 0).getBlock();
            Material blockType = blockUnder.getType();

            GameTeam team = arenaManager.getPlayerTeam(player);
            if (team == null ) return false;

            Material teamBlock = team.getTeamBlock();
            if (blockType.name().contains("_CONCRETE")) {
                if(blockType.equals(Material.WHITE_CONCRETE)){
                    return true;
                }
                return blockType.equals(teamBlock);
            }
        }

        return true;
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e){
        Player player = e.getPlayer();
        player.getInventory().clear();
        player.setHealth(20);
        player.setExhaustion(0);
        player.setFoodLevel(20);
        player.setLevel(0);
        player.setExp(0);
        if (player.getWorld().getName().equals("world")) player.setGameMode(GameMode.SURVIVAL);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        World deathWorld = player.getWorld();

        Location respawnLocation;

        if (deathWorld.getName().equals(ZenDaire.getInstance().getConfig().getString("lobby-spawn.world"))) {
            respawnLocation = ZenDaire.getInstance().getCacheManager().getLobbyLocation();
        } else {
            respawnLocation = deathWorld.getSpawnLocation();
        }

        event.setRespawnLocation(respawnLocation);
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();

        if (ZenDaire.recentlyDied.contains(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(LangUtil.getMessage("timeout"));
        }
    }
}
