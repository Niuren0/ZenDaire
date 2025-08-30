package com.softepen.zenDaire.manager;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.model.GameTeam;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.softepen.zenDaire.util.LangUtil;
import com.softepen.zenDaire.util.NLogger;
import com.softepen.zenDaire.util.SchematicUtil;
import lombok.Getter;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.*;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static com.softepen.zenDaire.util.LangUtil.sendClickableMessage;

public class ArenaManager {

    @Getter
    private HashMap<String, GameArena> arenas = new HashMap<>();

    @Getter
    private final Map<UUID, GameArena> playerArenaMap = new HashMap<>();

    @Getter
    private final Map<UUID, GameTeam> playerTeamMap = new HashMap<>();

    private final Configuration configuration;
    private ZenDaire main;
    private WorldManager worldManager;

    public ArenaManager() {
        main = ZenDaire.getInstance();
        configuration = main.getConfigurationManager().getWorldConfiguration().getConfiguration();
        worldManager = main.getWorldManager();
    }

    public void loadArenas() {
        arenas.clear();
        ConfigurationSection arenasSection = configuration.getConfigurationSection("arenas");
        if (arenasSection == null) {
            NLogger.warn("Herhangi bir arena bulunamadı!");
            return;
        }

        for (String arenaId : arenasSection.getKeys(false)) {
            loadArena(arenaId);
        }

        NLogger.info(arenas.size() + " adet arena şablonu başarıyla yüklendi.");
    }

    public void joinSpecificTeam(Player player, String arenaId, String teamId) {
        if (player == null || !player.isOnline()) return;

        GameArena arena = arenas.get(arenaId);
        if (arena == null) {
            player.sendMessage(LangUtil.getMessage("arena.arena-not-found"));
            return;
        }

        if(arena.getState() != GameState.WAITING && arena.getState() != GameState.STARTING) {
            player.sendMessage(LangUtil.getMessage("arena.arena-already-started"));
            return;
        }

        Optional<GameTeam> optionalTeam = arena.getTeams().stream()
                .filter(t -> t.getId().equalsIgnoreCase(teamId))
                .findFirst();

        if (optionalTeam.isEmpty()) {
            player.sendMessage(LangUtil.getMessage("team.team-not-found"));
            return;
        }

        GameTeam newTeam = optionalTeam.get();

        if (!player.hasPermission("zendaire.bypass.team")) {
            long minSize = arena.getTeams().stream().mapToLong(t -> t.getPlayers().size()).min().orElse(0);
            long maxSize = arena.getTeams().stream().mapToLong(t -> t.getPlayers().size()).max().orElse(0);

            if (newTeam.getPlayers().size() > minSize && (maxSize - minSize) >= 1) {
                player.sendMessage(LangUtil.getMessage("team.team-unbalanced"));
                return;
            }
        }

        if (playerArenaMap.containsKey(player.getUniqueId())) {

            GameArena currentArena = playerArenaMap.get(player.getUniqueId());
            GameTeam currentTeam = playerTeamMap.get(player.getUniqueId());

            if (currentArena != arena) {
                player.sendMessage(LangUtil.getMessage("arena.arena-switch-error"));
                return;
            }

            if (currentTeam == newTeam) {
                player.sendMessage(LangUtil.getMessage("team.already-in-this-team"));
                return;
            }

            if (newTeam.isFull(arena.getPlayerPerTeam())) {
                player.sendMessage(LangUtil.getMessage("team.team-full"));
                return;
            }

            if(currentTeam != null){
                currentTeam.removePlayer(player);
            }

            newTeam.addPlayer(player);
            playerTeamMap.put(player.getUniqueId(), newTeam);

            player.sendMessage(LangUtil.getMessage("team.team-switch").replace("%team%", newTeam.getName()));
            player.teleport(newTeam.getLobbyLocation());

        } else {

            if (arena.isFull()) {
                player.sendMessage(LangUtil.getMessage("arena.arena-full"));
                return;
            }

            if (newTeam.isFull(arena.getPlayerPerTeam())) {
                player.sendMessage(LangUtil.getMessage("team.team-full"));
                return;
            }

            newTeam.addPlayer(player);
            playerArenaMap.put(player.getUniqueId(), arena);
            playerTeamMap.put(player.getUniqueId(), newTeam);

            player.sendMessage(LangUtil.getMessage("team.team-join").replace("%team%", newTeam.getName()));
            player.teleport(newTeam.getLobbyLocation());
        }

        checkArenaStateAndManageCountdown(arena);
    }

    public void joinBestArena(Player player) {
        if (playerArenaMap.containsKey(player.getUniqueId())) {
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return;
        }

        if (ZenDaire.getInstance().getCacheManager().getTeamSelectCache().containsKey(player.getUniqueId())) {
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return;
        }

        Optional<GameArena> bestArenaOptional = arenas.values().stream()
                .filter(arena -> (arena.getState() == GameState.WAITING || arena.getState() == GameState.STARTING) && !arena.isFull())
                .max(Comparator.comparingInt(arena -> arena.getWorld().getPlayers().size()));

        if (bestArenaOptional.isPresent()) {
            GameArena bestArena = bestArenaOptional.get();
            playerArenaMap.put(player.getUniqueId(), bestArena);
            player.teleport(new Location(bestArena.getWorld(), 0, 250, 0));
            player.getInventory().addItem(ZenDaire.getInstance().getCacheManager().getTeamSelectItem());
            ZenDaire.getInstance().getCacheManager().getTeamSelectCache().put(player.getUniqueId(), bestArena);
        } else {
            player.sendMessage(LangUtil.getMessage("arena.no-available-arena"));
        }
        
        checkArenaStateAndManageCountdown(bestArenaOptional.orElse(null) != null ? bestArenaOptional.orElse(null) : null);
    }

    public void joinArena(Player player, GameArena arena) {
        if (player == null || !player.isOnline()) return;

        if (playerArenaMap.containsKey(player.getUniqueId())) {
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return;
        }

        if (arena.isFull()) {
            player.sendMessage(LangUtil.getMessage("arena.arena-full"));
            return;
        }

        if(arena.getState() != GameState.WAITING && arena.getState() != GameState.STARTING) {
            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(arena.getMainLocation());
        }

        playerArenaMap.put(player.getUniqueId(), arena);

        checkArenaStateAndManageCountdown(arena);
    }

    private void checkArenaStateAndManageCountdown(GameArena arena) {
        if (arena.getState() != GameState.WAITING) return;

        int currentPlayers = arena.getCurrentPlayers();
        int maxPlayers = arena.getMaxPlayers();

        if (currentPlayers >= maxPlayers || currentPlayers >= 4 || currentPlayers >= (maxPlayers / 2)) {
            arena.startCountdown();
        }
    }

    public void eliminatePlayer(Player player) {
        if (!isInArena(player)) return;

        GameArena arena = getPlayerGame(player);
        GameTeam team = getPlayerTeam(player);

        if (team != null) {
            team.removePlayer(player);
        }

        if(team.getPlayers().isEmpty()){
            Location min = new Location(arena.getWorld(), -45, 89, -55);
            Location max = new Location(arena.getWorld(), 5, 64, 10);
            SchematicUtil.replaceBlocksInArea(min, max, BlockTypes.get(team.getTeamBlock().name().toLowerCase()), BlockTypes.get("white_concrete"));
            arena.getTeams().remove(team);
        }

        player.setGameMode(GameMode.SPECTATOR);
        player.sendMessage(LangUtil.getMessage("eliminated.eliminated"));
        List<String> newGameMessage = main.getConfigurationManager().getLangConfiguration().getConfiguration().getStringList("new-game");
        for (String s : newGameMessage) {
            sendClickableMessage(player, s, LangUtil.getMessage("new-game.click-command"));
        }

        List<String> eliminateCommands = main.getConfig().getStringList("player-eliminate-commands");
        for(String s : eliminateCommands){
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s.replace("%player%", player.getName()));
        }

        leaveArena(player);

    }

    public void leaveArena(Player player) {
        if (!playerArenaMap.containsKey(player.getUniqueId())) {
            return;
        }

        GameArena arena = playerArenaMap.get(player.getUniqueId());
        GameTeam team = playerTeamMap.get(player.getUniqueId());

        if (team != null) {
            team.removePlayer(player);
        }
        playerArenaMap.remove(player.getUniqueId());
        playerTeamMap.remove(player.getUniqueId());

        player.sendMessage(LangUtil.getMessage("arena.arena-leave"));
        player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());

        int currentPlayers = arena.getCurrentPlayers();
        player.getInventory().clear();

        if (currentPlayers < 4 && arena.getState() == GameState.STARTING) {
            arena.stopCountdown();
        }

        if (arena.getState() == GameState.PLAYING && arena.getCurrentPlayers() <= 1) {
            if(!arena.getAllPlayers().isEmpty() && arena.getAllPlayers().getFirst() != null) {
                arena.winPlayer(arena.getAllPlayers().getFirst());
            }
            new BukkitRunnable(){
                @Override
                public void run() {
                    arena.endGame();
                }
            }.runTaskLater(ZenDaire.getInstance(), 160L);
        }
    }

    public GameArena getPlayerArena(Player player) {
        return playerArenaMap.get(player.getUniqueId());
    }

    public GameTeam getPlayerTeam(UUID uuid) {
        if(playerTeamMap.containsKey(uuid)){
            return playerTeamMap.get(uuid);
        }
        return null;
    }

    public void deleteArenas(){
        for (GameArena arena : arenas.values()) {
            if (arena.getWorld() != null) {
                worldManager.deleteWorldByName(arena.getId());
            }
        }
        arenas.clear();
        playerArenaMap.clear();
        playerTeamMap.clear();
    }

    public GameArena getArenaById(String arenaId) {
        return arenas.get(arenaId);
    }

    public boolean isInArena(Player player) {
        return playerArenaMap.containsKey(player.getUniqueId());
    }

    public GameArena getPlayerGame(Player player) {
        return playerArenaMap.get(player.getUniqueId());
    }

    public GameTeam getPlayerTeam(Player player) {
        return playerTeamMap.get(player.getUniqueId());
    }

    public void cleanupAndRecreateArena(GameArena arena) {
        if (arena == null || arena.getWorld() == null) {
            NLogger.error("Arena veya dünya geçersiz, temizlik ve yeniden oluşturma işlemi iptal edildi.");
            return;
        }
        String arenaId = arena.getId();
        World arenaWorld = arena.getWorld();

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : arenaWorld.getPlayers()) {
//                    player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
                    playerArenaMap.remove(player.getUniqueId());
                    playerTeamMap.remove(player.getUniqueId());
                }

                for (Entity entity : arenaWorld.getEntities()) {
                    if (!(entity instanceof Player)) {
                        entity.remove();
                    }
                }
            }
        }.runTaskLater(main, 5L);

        arenas.remove(arenaId);

        new BukkitRunnable(){
            @Override
            public void run() {
                if(loadArena(arenaId)) {
                    NLogger.info(arenaId + " arenası yeniden yüklendi.");
                    arena.setState(GameState.PLAYING);
                } else {
                    NLogger.error(arenaId + " arenası yeniden yüklenemedi!");
                }

            }
        }.runTaskLater(main, 10L);

    }

    public int getMaxPlayerPerTeam(GameArena arena) {
        int totalPlayers = arena.getCurrentPlayers();
        int maxPlayers = arena.getMaxPlayers();
        int teams = arena.getTeams().size();

        if (totalPlayers <= teams) {
            return 1;
        }

        double playersPerTeam = Math.ceil((double)totalPlayers / teams);
        return (int) Math.min(playersPerTeam, Math.ceil((double)maxPlayers / teams));
    }


    public boolean loadArena(String arenaId) {
        arenas.remove(arenaId);

        ConfigurationSection arenaSection = configuration.getConfigurationSection("arenas." + arenaId);
        if (arenaSection == null) {
            NLogger.warn("'" + arenaId + "' adlı arena worlds.yml dosyasında bulunamadı.");
            return false;
        }

//        worldManager.deleteWorldByName(arenaId);
//        worldManager.createVoidWorld(arenaId);

        NLogger.info("'" + arenaId + "' arenası yükleniyor...");

        try {
            int maxPlayers = arenaSection.getInt("max-player");
            String schematicName = arenaSection.getString("schematic");
            String displayName = ChatColor.translateAlternateColorCodes('&', arenaSection.getString("display-name", arenaId));
            World world = Bukkit.getWorld(arenaId);

            String placeholder = arenaSection.getString("item-amount", "1");
            String parsed = PlaceholderAPI.setPlaceholders(null, placeholder);
            int itemAmount = 0;
            try {
                itemAmount = Integer.parseInt(parsed);
            } catch (NumberFormatException ignored) {}

            if (world == null) {
                world = worldManager.createVoidWorld(arenaId);
                if (world == null) {
                    NLogger.error("Arena '" + arenaId + "' için belirtilen dünya '" + arenaId + "' sunucuda yüklü değil!");
                    return false;
                }
            }

            List<GameTeam> teamList = new ArrayList<>();
            ConfigurationSection teamsSection = arenaSection.getConfigurationSection("teams");
            if (teamsSection != null) {
                for (String teamId : teamsSection.getKeys(false)) {
                    try {
                        ConfigurationSection teamSection = teamsSection.getConfigurationSection(teamId);
                        String name = ChatColor.translateAlternateColorCodes('&', teamSection.getString("name"));
                        ChatColor color = ChatColor.valueOf(teamSection.getString("color").toUpperCase());
                        Material block = Material.valueOf(teamSection.getString("block").toUpperCase());
                        String[] spawnRaw = teamSection.getString("spawn").split(",");
                        Location spawn = new Location(world, Double.parseDouble(spawnRaw[0].trim()), Double.parseDouble(spawnRaw[1].trim()), Double.parseDouble(spawnRaw[2].trim()), Float.parseFloat(spawnRaw[3].trim()), Float.parseFloat(spawnRaw[4].trim()));
                        String[] lobbyRaw = teamSection.getString("lobby").split(",");
                        Location lobby = new Location(world, Double.parseDouble(lobbyRaw[0].trim()), Double.parseDouble(lobbyRaw[1].trim()), Double.parseDouble(lobbyRaw[2].trim()), Float.parseFloat(lobbyRaw[3].trim()), Float.parseFloat(lobbyRaw[4].trim()));
                        teamList.add(new GameTeam(teamId, name, color, spawn, block, lobby));
                    } catch (Exception e) {
                        NLogger.warn("Arena '" + arenaId + "' içindeki '" + teamId + "' takımı yüklenemedi! worlds.yml kontrol edin.");
                    }
                }
            }

            if (teamList.isEmpty()) {
                NLogger.warn("Arena '" + arenaId + "' için hiç geçerli takım bulunamadı, arena yüklenmiyor.");
                return false;
            }

            GameArena arena = new GameArena(arenaId, world, itemAmount, teamList, maxPlayers, schematicName, displayName);
            arenas.put(arenaId, arena);
            Location pasteLocation = new Location(world, 0, 64, 0);
            SchematicUtil.paste(arena.getSchematicName(), pasteLocation);

            SchematicUtil.paste(main.getConfig().getString("team-select-schematic"), pasteLocation.clone().add(0,186,0));

            NLogger.info("Arena '" + arenaId + "' başarıyla yüklendi/yeniden yüklendi.");
            world.getWorldBorder().setSize(100);
            world.setTime(6000L);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            NLogger.error("Arena '" + arenaId + "' yüklenirken genel bir hata oluştu!");
            return false;
        }
    }

}
