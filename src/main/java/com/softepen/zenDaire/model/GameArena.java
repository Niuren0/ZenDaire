package com.softepen.zenDaire.model;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.CacheManager;
import com.softepen.zenDaire.util.LangUtil;
import com.softepen.zenDaire.util.SchematicUtil;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.block.BlockTypes;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.softepen.zenDaire.util.GroupUtil.*;
import static com.softepen.zenDaire.util.SchematicUtil.clearArenaForDeathmatch;

@Getter
@Setter
public class GameArena {

    private List<Player> firstPlayers = new ArrayList<>();

    private final String id;
    private final String displayName;
    private final World world;
    private final int itemAmount;
    private final List<GameTeam> teams;
    private final int maxPlayers;

    private GamePhase phase;
    private GameState state;
    private final String schematicName;

    private BukkitTask phaseTask;

    private Location mainLocation;

    private boolean preventPvp;

    CacheManager cacheManager = ZenDaire.getInstance().getCacheManager();

    private BukkitTask countdownTask;
    private int countdownTime = cacheManager.getStartingDuration();

    private int phaseLootDuration = cacheManager.getPhaseDurations().get("LOOT_PHASE");
    private int phaseOneDuration = cacheManager.getPhaseDurations().get("PHASE_ONE");
    private int phaseTwoDuration = cacheManager.getPhaseDurations().get("PHASE_TWO");
    private int phaseThreeDuration = cacheManager.getPhaseDurations().get("PHASE_THREE");
    private int finalPhaseDuration = cacheManager.getPhaseDurations().get("FINAL_PHASE");

    private Sound phaseLootSound = Sound.valueOf(cacheManager.getSounds().get("LOOT_PHASE"));
    private Sound phaseOneSound = Sound.valueOf(cacheManager.getSounds().get("PHASE_ONE"));
    private Sound phaseTwoSound = Sound.valueOf(cacheManager.getSounds().get("PHASE_TWO"));
    private Sound phaseThreeSound = Sound.valueOf(cacheManager.getSounds().get("PHASE_THREE"));
    private Sound finalPhaseSound = Sound.valueOf(cacheManager.getSounds().get("FINAL_PHASE"));
    private Sound winSound = Sound.valueOf(cacheManager.getSounds().get("WIN"));

    public GameArena(String id, World world, int itemAmount, List<GameTeam> teams, int maxPlayers, String schematicName, String displayName) {
        this.id = id;
        this.world = world;
        this.itemAmount = itemAmount;
        this.teams = teams;
        this.maxPlayers = maxPlayers;
        this.phase = GamePhase.NO_PHASE;
        this.state = GameState.WAITING;
        this.schematicName = schematicName;
        this.mainLocation = new Location(world, -21, 70, -22);
        this.displayName = displayName;
    }

    public int getCurrentPlayers() {
        return teams.stream().mapToInt(team -> team.getPlayers().size()).sum();
    }

    public int getPlayerPerTeam() {
        int teamCount = this.teams.size();
        if (teamCount == 0) return 0;
        return (int) Math.ceil((double) this.maxPlayers / teamCount);
    }

    public boolean isFull() {
        return getCurrentPlayers() >= maxPlayers;
    }

    public void startCountdown() {
        if (this.state == GameState.STARTING || this.state == GameState.PLAYING) {
            return;
        }

        this.state = GameState.STARTING;
        this.countdownTask = new BukkitRunnable() {
            @Override
            public void run() {

                if(state == GameState.PLAYING){
                    countdownTime = 0;
                    this.cancel();
                    return;
                }

                if (countdownTime == 15) {
                    for (Player player : world.getPlayers()) {
                        if (player.getGameMode() != GameMode.SURVIVAL) {

                            GameTeam plteam = ZenDaire.getInstance().getArenaManager().getPlayerTeam(player);

                            player.setGameMode(GameMode.SURVIVAL);

                            if (plteam == null) {
                                if (!ZenDaire.getInstance().getArenaManager().isInArena(player)) {
                                    player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
                                } else player.teleport(new Location(world, 0, 250, 0));

                            } else player.teleport(plteam.getLobbyLocation());

                        }
                    }
                }

                if (countdownTime <= 0) {
                    startGame();
                    this.cancel();
                    return;
                }

                broadcastTitle(ChatColor.YELLOW + "" + countdownTime, ChatColor.GREEN + "Oyun Başlıyor...", 10, 70, 20);
                broadcastSound("team-select");
                broadcastActionbar(LangUtil.getMessage("game.countdown-actionbar").replace("%countdown%", countdownTime+""));
                countdownTime--;
            }
        }.runTaskTimer(ZenDaire.getInstance(), 0L, 20L);
    }

    public void stopCountdown() {
        if (countdownTask != null && !countdownTask.isCancelled()) {
            countdownTask.cancel();
            countdownTask = null;
        }
        this.state = GameState.WAITING;
        this.countdownTime = 60;
        broadcastMessage(LangUtil.getMessage("arena.not-enough-player"));
    }

    public void startGame() {
        if (this.state == GameState.PLAYING || this.state == GameState.ENDING) {
            return;
        }

        if(!isArenaValid()){
            this.countdownTask.cancel();
            return;
        }

        List<UUID> uuids = cacheManager.getTeamSelectCache()
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() == this)
                .map(Map.Entry::getKey)
                .toList();

        for(UUID uuid : uuids){
            Player player = Bukkit.getPlayer(uuid);
            cacheManager.getTeamSelectCache().remove(uuid);
            ZenDaire.getInstance().getArenaManager().getPlayerArenaMap().remove(uuid);

            if (player != null) {
                player.teleport(this.getMainLocation());
                player.setGameMode(GameMode.SPECTATOR);
                player.getInventory().clear();

                player.getInventory().remove(cacheManager.getTeamSelectItem());
            }
        }

        this.state = GameState.PLAYING;
        this.phase = GamePhase.LOOT_PHASE;
        cacheManager.getActiveArenas().add(this);
        broadcastSound("phase");
        broadcastTitle(LangUtil.getMessage("game-started.title"), LangUtil.getMessage("game-started.subtitle").replace("%phase%", this.phase.getDisplayName()), 10, 70, 20);
        broadcastMessage(LangUtil.getMessage("game.selecting-random-player"));

        List<GameTeam> teamsCopy = new ArrayList<>(teams);

        for(GameTeam team : teamsCopy){
            Location spawnLocation = team.getSpawnLocation();
            spawnLocation.setWorld(this.world);
            team.getPlayers().forEach(player -> {
                if(ZenDaire.getInstance().getArenaManager().getPlayerTeam(player.getUniqueId()) == null){
                    player.teleport(cacheManager.getLobbyLocation());
                }
                player.setLevel(0);
                player.setExp(0);
                player.teleport(spawnLocation);
                player.getInventory().clear();
            });
        }

         new BukkitRunnable() {
            @Override

            public void run() {
                scheduleRandomPlayerSelection();
                placeShulkers(phase);
            }
        }.runTaskLater(ZenDaire.getInstance(), 0L);


        GameArena arena = this;
        this.preventPvp = true;
        int total = cacheManager.getPvpPreventDuration();
        BossBar bar = Bukkit.createBossBar(LangUtil.getMessage("game.pvp-prevent-bossbar").replace("%time%", "" + total), BarColor.GREEN, BarStyle.SOLID);
        for (Player p : this.world.getPlayers()) bar.addPlayer(p);
        new BukkitRunnable() {
            int t = total;
            public void run() {
                if (t <= 0) {
                    bar.setTitle(LangUtil.getMessage("game.pvp-prevent-bossbar2"));
                    bar.setColor(BarColor.RED);
                    bar.setProgress(0);
                    bar.removeAll();
                    cancel();
                    arena.preventPvp = false;

                    return;
                }

                double progress = (double) t / total;
                if (progress > 0.6) bar.setColor(BarColor.GREEN);
                else if (progress > 0.3) bar.setColor(BarColor.YELLOW);
                else bar.setColor(BarColor.RED);

                bar.setTitle(LangUtil.getMessage("game.pvp-prevent-bossbar").replace("%time%", "" + t));
                bar.setProgress(progress);
                t--;
            }
        }.runTaskTimer(ZenDaire.getInstance(), 0L, 20L);




        // Phase Loot
        this.phaseTask = new BukkitRunnable(){

            @Override
            public void run() {
                if(state != GameState.PLAYING){
                    this.cancel();
                    return;
                }
                switch (phase){
                    case LOOT_PHASE:
                        if(phaseLootDuration > 0){
                            setExperienceForAllPlayers(phaseLootDuration);
                            phaseLootDuration--;
                        }else{
                            phase = GamePhase.PHASE_ONE;
                            Bukkit.getScheduler().runTask(ZenDaire.getInstance(), () -> cleanEmptyTeams());
                            placeShulkers(phase);
                            teleportPlayersToSpawn();
                            scheduleRandomPlayerSelection();
                            announcePhaseChange();
                            new BukkitRunnable(){
                                @Override
                                public void run() {
                                    clearShulkers();
                                }
                            }.runTaskLater(ZenDaire.getInstance(), cacheManager.getShulkerDuration()*20L);

                        }
                        break;
                    case PHASE_ONE:
                        if (phaseOneDuration > 0) {
                            setExperienceForAllPlayers(phaseOneDuration);
                            phaseOneDuration--;
                        } else {
                            phase = GamePhase.PHASE_TWO;
                            Bukkit.getScheduler().runTask(ZenDaire.getInstance(), () -> cleanEmptyTeams());
                            placeShulkers(phase);
                            teleportPlayersToSpawn();
                            scheduleRandomPlayerSelection();
                            announcePhaseChange();
                            new BukkitRunnable(){
                                @Override
                                public void run() {
                                    clearShulkers();
                                }
                            }.runTaskLater(ZenDaire.getInstance(), cacheManager.getShulkerDuration()*20L);
                        }
                        break;

                    case PHASE_TWO:
                        if (phaseTwoDuration > 0) {
                            setExperienceForAllPlayers(phaseTwoDuration);
                            phaseTwoDuration--;
                        } else {
                            phase = GamePhase.PHASE_THREE;
                            Bukkit.getScheduler().runTask(ZenDaire.getInstance(), () -> cleanEmptyTeams());
                            placeShulkers(phase);
                            announcePhaseChange();
                            teleportPlayersToSpawn();
                            scheduleRandomPlayerSelection();
                            new BukkitRunnable(){
                                @Override
                                public void run() {
                                    clearShulkers();
                                }
                            }.runTaskLater(ZenDaire.getInstance(), cacheManager.getShulkerDuration()*20L);
                        }
                        break;

                    case PHASE_THREE:
                        if (phaseThreeDuration > 0) {
                            setExperienceForAllPlayers(phaseThreeDuration);
                            phaseThreeDuration--;
                        } else {
                            phase = GamePhase.FINAL_PHASE;
                            world.getWorldBorder().setCenter(mainLocation.clone().add(-0.5, 0, -0.5));
                            world.getWorldBorder().setSize(100);

                            int finalDuration = finalPhaseDuration / 3;
                            world.getWorldBorder().setSize(7.0, (finalDuration * 2));
                            Location min = new Location(world, -45, 89, -55);
                            Location max = new Location(world, 5, 64, 10);
                            List<GameTeam> teams = cacheManager.getActiveArenas().stream()
                                    .filter(arena -> arena.getId().equals(id))
                                    .flatMap(arena -> arena.getTeams().stream())
                                    .toList();

                            for(GameTeam team : teams){
                                SchematicUtil.replaceBlocksInArea(min, max, BlockTypes.get("minecraft:" + team.getTeamBlock().name().toLowerCase().replace("ı", "i")), BlockTypes.WHITE_CONCRETE);
                                SchematicUtil.replaceBlocksInArea(min, max, BlockTypes.COBWEB, BlockTypes.WHITE_CONCRETE);
                                clearArenaForDeathmatch(min, max);
                            }

                            announcePhaseChange();
                            for(GameTeam team : teams){
                                team.getPlayers().forEach(player -> {
                                    player.teleport(team.getSpawnLocation().clone().add(0, -3, 0));
                                });
                            }
                        }
                        break;

                    case FINAL_PHASE:
                        if (finalPhaseDuration > 0) {

                            setExperienceForAllPlayers(finalPhaseDuration);
                            finalPhaseDuration--;
                        } else {
                            endGame();
                            this.cancel();
                        }
                        break;

                    case NO_PHASE:
                        endGame();
                        this.cancel();
                        break;
                }

            }
        }.runTaskTimer(ZenDaire.getInstance(), 0L, 20L);
        cacheManager.getActiveArenaTasks().put(id, this.phaseTask);
    }

    public void endGame() {
        this.state = GameState.ENDING;
        this.phase = GamePhase.NO_PHASE;
        if (countdownTask != null && !countdownTask.isCancelled()) {
            countdownTask.cancel();
            countdownTask = null;
        }

        if (phaseTask != null && !phaseTask.isCancelled()) {
            phaseTask.cancel();
            phaseTask = null;
        }

        cacheManager.getActiveArenaTasks().remove(id);

        cacheManager.getActiveArenas().remove(this);
        ZenDaire.getInstance().getArenaManager().getArenas().remove(id);

        for(Player p : world.getPlayers()){
            ZenDaire.getInstance().getArenaManager().getPlayerArenaMap().remove(p.getUniqueId());
            ZenDaire.getInstance().getArenaManager().getPlayerTeamMap().remove(p.getUniqueId());
            p.getInventory().clear();
            p.teleport(cacheManager.getLobbyLocation());
        }

        new BukkitRunnable(){
            @Override
            public void run() {
                ZenDaire.getInstance().getArenaManager().cleanupAndRecreateArena(GameArena.this);
            }
        }.runTaskLater(ZenDaire.getInstance(), 20L);
    }

    public void winPlayer(Player p) {
        String group = getPlayerGroup(p, "win");
        List<String> commands = getGroupCommands(group, "win");
        for (String command : commands) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", p.getName()));
        }

        broadcastSound("win");
        broadcastTitle(LangUtil.getMessage("game.player-win-title").replace("%player%", p.getName()), LangUtil.getMessage("game.player-win-subtitle").replace("%player%", p.getName()), 10, 120, 20);
        broadcastMessage(LangUtil.getMessage("game.player-win-message").replace("%player%", p.getName()));

        ZenDaire.getInstance().getArenaManager().getPlayerArenaMap().remove(p.getUniqueId());
        ZenDaire.getInstance().getArenaManager().getPlayerTeamMap().remove(p.getUniqueId());
        p.getInventory().clear();
    }

    public void broadcastMessage(String message) {
        for (Player player : world.getPlayers()) {
            player.sendMessage(message);
        }
    }

    public void broadcastTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        for (Player player : world.getPlayers()) {
            player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
        }
    }

    public void broadcastActionbar(String actionbar) {
        for(Player player : world.getPlayers()){
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(actionbar));
        }
    }

    public void broadcastTitleTeam(String title, String subtitle, int fadeIn, int stay, int fadeOut, GameTeam team){
        for (Player player : team.getPlayers()) {
            player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
        }
    }

    public void setExperienceForAllPlayers(int experience) {
        for (Player player : getAllPlayers()) {
            player.setLevel(experience);
        }
    }

    public List<Player> getAllPlayers() {
        return teams.stream()
                .flatMap(team -> team.getPlayers().stream())
                .toList();
    }

    private Player getRandomPlayerFromTeam(GameTeam gameTeam){
        List<Player> players = gameTeam.getPlayers();
        if (players.isEmpty()) {
            return null;
        }
        return players.get((int) (Math.random() * players.size()));
    }

    private void scheduleRandomPlayerSelection() {
        int countdownSeconds = cacheManager.getFirstPlayerDelay();
        World world = this.getWorld();

        new BukkitRunnable() {
            int countdown = countdownSeconds;

            @Override
            public void run() {
                if (state != GameState.PLAYING) {
                    cancel();
                    return;
                }

                if (countdown > 0) {
                    for (Player player : world.getPlayers()) {
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                        player.sendTitle(
                                "§e" + countdown,
                                "§7Rastgele oyuncular seçiliyor...",
                                0, 20, 10
                        );
                    }
                    countdown--;
                } else {
                    for (Player player : world.getPlayers()) {
                        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    }

                    selectAndAnnounceRandomPlayers();

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            for (GameTeam team : teams) {
                                List<Player> players = team.getPlayers();
                                if (players.isEmpty()) continue;

                                for (Player player : players) {
                                    if (!firstPlayers.contains(player)) {
                                        player.teleport(team.getSpawnLocation().clone().add(0, -3, 0));
                                        player.addPotionEffect(new PotionEffect(
                                                PotionEffectType.SLOW_FALLING,
                                                2 * 20,
                                                0,
                                                true,
                                                true
                                        ));
                                    }
                                }
                            }
                        }
                    }.runTaskLater(ZenDaire.getInstance(), cacheManager.getAllPlayersDelay() * 20L);

                    cancel();
                }
            }
        }.runTaskTimer(ZenDaire.getInstance(), 0L, 20L);
    }

    private void selectAndAnnounceRandomPlayers() {
        if(!firstPlayers.isEmpty()) firstPlayers.clear();
        if (state != GameState.PLAYING) return;

        for (GameTeam team : teams) {
            Player randomPlayer = getRandomPlayerFromTeam(team);
            if (randomPlayer != null) {
                firstPlayers.add(randomPlayer);
                broadcastTitleTeam(LangUtil.getMessage("player-selected.title"), LangUtil.getMessage("player-selected.subtitle").replace("%player%", randomPlayer.getName()), 10, 70, 20, team);
                randomPlayer.teleport(team.getSpawnLocation().clone().add(0,-3,0));
                randomPlayer.addPotionEffect(new PotionEffect(
                        PotionEffectType.SLOW_FALLING,
                        2 * 20,
                        0,
                        true,
                        true
                ));
            }
        }
    }

    private void teleportPlayersToSpawn() {
        for (GameTeam team : teams) {
            for (Player player : team.getPlayers()) {
                player.setGameMode(GameMode.SURVIVAL);
                player.teleport(team.getSpawnLocation());
            }
        }
    }

    private boolean isArenaValid() {
        return this.state != GameState.ENDING
                && this.world != null
                && !this.teams.isEmpty()
                && getCurrentPlayers() >= 1;
    }

    private void placeShulkers(GamePhase phase){
        Location center = new Location(world, -21.5, 69, -22.5);

        int centerX = center.getBlockX();
        int centerY = center.getBlockY();
        int centerZ = center.getBlockZ();

        Material material = cacheManager.getShulkerBlockTypes().get(phase);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block block = world.getBlockAt(centerX + dx, centerY, centerZ + dz);
                block.setType(material);
            }
        }

        Bukkit.getScheduler().runTaskLater(ZenDaire.getInstance(), () -> {
            List<Loot> loots = cacheManager.getLootItems().get(phase);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block block = world.getBlockAt(centerX + dx, centerY, centerZ + dz);
                    BlockState state = block.getState();

                    if (state instanceof ShulkerBox shulkerBox) {
                        Inventory inventory = shulkerBox.getSnapshotInventory();
                        Random random = new Random();
                        List<Integer> emptySlots = IntStream.range(0, inventory.getSize())
                                .boxed()
                                .collect(Collectors.toList());
                        Collections.shuffle(emptySlots);

                        int slotIndex = 0;

                        for (Loot loot : loots) {
                            double chance = loot.getChance();
                            double roll = random.nextDouble() * 100;
                            if (roll <= chance) {
                                ItemStack item = loot.getItem();
                                if (item != null && item.getType() != Material.AIR && slotIndex < emptySlots.size()) {
                                    int randomSlot = emptySlots.get(slotIndex++);
                                    inventory.setItem(randomSlot, item.clone());
                                }
                            }
                        }

                        shulkerBox.update(true, true);
                    }
                }
            }
        }, 1L);
    }

    private void clearShulkers(){
        Location center = new Location(world, -21.5, 69, -22.5);

        int centerX = center.getBlockX();
        int centerY = center.getBlockY();
        int centerZ = center.getBlockZ();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block block = world.getBlockAt(centerX + dx, centerY, centerZ + dz);
                block.setType(Material.AIR);
            }
        }
    }

    private void cleanEmptyTeams(){
        Location min = new Location(world, -45, 64, -55);
        Location max = new Location(world, 5, 89, 10);
        for(GameTeam team : teams) {
            if (team.getPlayers().isEmpty()) {
                BlockType teamBlock = BlockTypes.get(team.getTeamBlock().name().toLowerCase(Locale.ENGLISH));
                SchematicUtil.replaceBlocksInArea(min, max, teamBlock, BlockTypes.get("white_concrete"));
            }
        }
    }

    public void announcePhaseChange() {
        broadcastTitle(LangUtil.getMessage("phase-change.title"), LangUtil.getMessage("phase-change.subtitle").replace("%phase%", phase.getDisplayName()), 10, 70, 20);
        broadcastSound("phase");
    }

    public void broadcastSound(String s) {
        Sound sound = null;

        if (s.toLowerCase(Locale.ROOT).equals("phase")) {
            switch (phase) {
                case GamePhase.LOOT_PHASE -> sound = phaseLootSound;
                case GamePhase.PHASE_ONE -> sound = phaseOneSound;
                case GamePhase.PHASE_TWO -> sound = phaseTwoSound;
                case GamePhase.PHASE_THREE -> sound = phaseThreeSound;
                case GamePhase.FINAL_PHASE -> sound = finalPhaseSound;
            }
        } else {
            switch (s.toLowerCase(Locale.ROOT)) {
                case "win" -> sound = winSound;
                case "end" -> sound = phaseLootSound;
                case "team-select" -> sound = Sound.ENTITY_EXPERIENCE_ORB_PICKUP;
            }
        }

        if (sound == null) return;

        for (Player player : world.getPlayers()) {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
    }
}