package com.softepen.zenDaire.integration;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GamePhase;
import com.softepen.zenDaire.model.GameTeam;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class PlaceholderIntegration extends PlaceholderExpansion {

    @Override
    public String getAuthor() {
        return "Niuren_"; //
    }

    @Override
    public String getIdentifier() {
        return "zendaire"; //
    }

    @Override
    public String getVersion() {
        return "1.0.0"; //
    }
    /*
    %zendaire_arena_name%
    %zendaire_arena_phase%
    %zendaire_arena_players%
    %zendaire_arena_maxPlayers%
    %zendaire_arena_team%
    %zendaire_arena_teamPlayers%
    %zendaire_arena_teamMaxPlayers%
    %zendaire_arena_&k%
    %zendaire_arena_world_online%
    */
    @Override
    public String onPlaceholderRequest(Player player, String params) {
        String[] parts = params.split("_");
        if(parts.length >= 2){
            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("name")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if (arena != null) {
                    return arena.getDisplayName();
                }
                return player.getWorld().getName();
            }
            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("phase")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GamePhase phase = arena.getPhase();
                    if(phase != null) {
                        return phase.getDisplayName();
                    }
                }
            }
            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("players")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    return arena.getCurrentPlayers()+"";
                }
            }
            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("maxPlayers")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    return arena.getMaxPlayers()+"";
                }
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("team")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GameTeam gameTeam = ZenDaire.getInstance().getArenaManager().getPlayerTeam(player.getUniqueId());
                    if(gameTeam != null){
                        return gameTeam.getName();
                    } else return "-";
                };
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("teamPlayers")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GameTeam gameTeam = ZenDaire.getInstance().getArenaManager().getPlayerTeam(player.getUniqueId());
                    if(gameTeam != null){
                        return gameTeam.getPlayers().size()+"";
                    }
                }
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("teamMaxPlayers")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GameTeam gameTeam = ZenDaire.getInstance().getArenaManager().getPlayerTeam(player.getUniqueId());
                    if(gameTeam != null){
                        return ZenDaire.getInstance().getArenaManager().getMaxPlayerPerTeam(arena)+"";
                    }
                }
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("&k")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GamePhase phase = arena.getPhase();
                    if(phase.equals(GamePhase.FINAL_PHASE) && player.getGameMode() == GameMode.SURVIVAL){
                        return "&k";
                    }
                }
            }

            if (parts.length > 3 && parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("world") && parts[2].equalsIgnoreCase("online")) {
                World world = Bukkit.getWorld(parts[3]);
                if (world != null) return String.valueOf(world.getPlayers().size());
                else return "0";
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("world") && parts[2].equalsIgnoreCase("online")) {
                return "" + player.getWorld().getPlayers().size();
            }

            if(parts[0].equalsIgnoreCase("arena") && parts[1].equalsIgnoreCase("tour")) {
                GameArena arena = ZenDaire.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null) {
                    GamePhase phase = arena.getPhase();
                    if(phase.equals(GamePhase.LOOT_PHASE)){
                        return 1+"";
                    }
                    if(phase.equals(GamePhase.PHASE_ONE)){
                        return 2+"";
                    }
                    if(phase.equals(GamePhase.PHASE_TWO)){
                        return 3+"";
                    }
                    if(phase.equals(GamePhase.PHASE_THREE)){
                        return 4+"";
                    }
                    if(phase.equals(GamePhase.FINAL_PHASE)){
                        return 5+"";
                    }
                    return "-";
                }
            }
        }
        return "";
    }

    @Override
    public boolean persist() {
        return true;
    }
}
