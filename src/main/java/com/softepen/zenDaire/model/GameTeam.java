package com.softepen.zenDaire.model;

import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
public class GameTeam {

    private final String id;
    private final String name;
    private final ChatColor color;
    private final List<Player> players = new ArrayList<>();
    private final Location spawnLocation;
    private final Location lobbyLocation;
    private final Material teamBlock;

    public GameTeam(String id, String name, ChatColor color, Location spawnLocation, Material teamBlock, Location lobbyLocation) {
        this.name = name;
        this.id = id;
        this.color = color;
        this.spawnLocation = spawnLocation;
        this.teamBlock = teamBlock;
        this.lobbyLocation = lobbyLocation;
    }

    public void addPlayer(Player player) {
        this.players.add(player);
    }

    public void removePlayer(Player player) {
        this.players.remove(player);
    }

    public boolean isFull(int maxPlayerPerTeam) {
        return players.size() >= maxPlayerPerTeam;
    }

}