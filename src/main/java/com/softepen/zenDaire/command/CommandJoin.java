package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CommandJoin implements TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)){
            return true;
        }

        if(ZenDaire.getInstance().getArenaManager().isInArena(player)){
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return true;
        }

        if(ZenDaire.getInstance().getCacheManager().getTeamSelectCache().containsKey(player.getUniqueId())){
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return true;
        }

        if(args.length > 0){
            GameArena arena = ZenDaire.getInstance().getArenaManager().getArenaById(args[0]);
            if(arena == null){
                player.sendMessage(LangUtil.getMessage("arena.arena-not-found"));
                return true;
            }

            if(arena.getState() == GameState.PLAYING || arena.getState() == GameState.ENDING){
                player.sendMessage(LangUtil.getMessage("arena.arena-already-started"));
                return true;
            }

            player.teleport(new Location(arena.getWorld(), 0, 288, 0));
            player.getInventory().addItem(ZenDaire.getInstance().getCacheManager().getTeamSelectItem());
            ZenDaire.getInstance().getCacheManager().getTeamSelectCache().put(player.getUniqueId(), arena);
            ZenDaire.getInstance().getArenaManager().joinArena(player, arena);
        } else {
            ZenDaire.getInstance().getArenaManager().joinBestArena(player);
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        List<String> COMMANDS = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("zendaire.admin") || sender.isOp()) {
                COMMANDS.addAll(ZenDaire.getInstance().getArenaManager().getArenas().values().stream()
                        .map(GameArena::getId)
                        .toList());
            }
        }

        StringUtil.copyPartialMatches(args[0], COMMANDS, completions);

        return completions;
    }
}
