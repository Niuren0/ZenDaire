package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ShopManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CommandAdmin implements TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(sender instanceof Player player){
            if(player.isOp() || player.hasPermission("zendaire.admin")) {
                if(args.length > 0 && args[0].equalsIgnoreCase("reload")){
                    ZenDaire.getInstance().reloadConfig();
                    ZenDaire.getInstance().saveDefaultConfig();
                    ZenDaire.getInstance().saveConfig();

                    ZenDaire.getInstance().getConfigurationManager().getLangConfiguration().reloadConfiguration();
                    ZenDaire.getInstance().getConfigurationManager().getShopConfiguration().reloadConfiguration();
                    ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().reloadConfiguration();
                    ZenDaire.getInstance().getConfigurationManager().getWorldConfiguration().reloadConfiguration();

                    ZenDaire.getInstance().getCacheManager().loadPhaseDurations();
                    ZenDaire.getInstance().getCacheManager().loadSounds();
                    ZenDaire.getInstance().getCacheManager().loadShulkerBoxes();
                    ZenDaire.getInstance().getCacheManager().loadLootItems();
                    ZenDaire.getInstance().getCacheManager().loadSpecialItems();
                    ZenDaire.getInstance().getCacheManager().loadTeamSelectItem();
                    ZenDaire.getInstance().getCacheManager().loadLobbyLocation();

                    ZenDaire.getInstance().getShopManager().loadItems();

                    player.sendMessage(LangUtil.getMessage("admin.reload-success"));
                }
                if(args.length > 1 && args[0].equalsIgnoreCase("start")){
                    String arenaId = args[1];
                    if(ZenDaire.getInstance().getArenaManager().getArenaById(arenaId) == null){
                        player.sendMessage(LangUtil.getMessage("arena.arena-not-found"));
                        return false;
                    }

                    GameArena gameArena = ZenDaire.getInstance().getArenaManager().getArenaById(arenaId);
                    if (gameArena.getState() != GameState.PLAYING && gameArena.getState() != GameState.ENDING) {
                        if (gameArena.getCurrentPlayers() > 0) {
                            gameArena.startGame();
                            player.sendMessage(LangUtil.getMessage("arena.arena-force-start").replace("%arena%", arenaId));
                        } else {
                            player.sendMessage(LangUtil.getMessage("arena.arena-no-players"));
                        }
                    }
                }

                if (args.length > 1 && args[0].equalsIgnoreCase("reset")) {
                    String arenaId = args[1];
                    if (ZenDaire.getInstance().getArenaManager().getArenaById(arenaId) != null) {

                        GameArena gameArena = ZenDaire.getInstance().getArenaManager().getArenaById(arenaId);
                        for (Player arenaPlayer : gameArena.getAllPlayers()) {
                            ZenDaire.getInstance().getArenaManager().leaveArena(arenaPlayer);
                        }

                        gameArena.endGame();

                        player.sendMessage(LangUtil.getMessage("arena.arena-force-end").replace("%arena%", arenaId));
                    } else {
                        player.sendMessage(LangUtil.getMessage("arena.arena-not-found").replace("%arena%", arenaId));
                    }
                }
            }
        }
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        List<String> COMMANDS = new ArrayList<>();

        if (sender.hasPermission("zendaire.admin") || sender.isOp()) {
            if (args.length == 1) {
                COMMANDS.add("reload");
                COMMANDS.add("start");
                COMMANDS.add("reset");
                StringUtil.copyPartialMatches(args[0], COMMANDS, completions);
            } else if (args.length == 2) {
                COMMANDS.addAll(ZenDaire.getInstance().getArenaManager().getArenas().keySet().stream().toList());
                StringUtil.copyPartialMatches(args[1], COMMANDS, completions);
            }
        }

        return completions;
    }
}
