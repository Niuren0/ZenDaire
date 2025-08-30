package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class CommandLeave implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof org.bukkit.entity.Player player)) {
            sender.sendMessage("Bu komutu sadece oyuncular kullanabilir.");
            return true;
        }

        if (ZenDaire.getInstance().getArenaManager().isInArena(player)) {
            ZenDaire.getInstance().getArenaManager().leaveArena(player);
        } else {
            player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
            player.setGameMode(GameMode.SURVIVAL);
        }

        if(ZenDaire.getInstance().getCacheManager().getTeamSelectCache().containsKey(player.getUniqueId())) {
            ZenDaire.getInstance().getCacheManager().getTeamSelectCache().remove(player.getUniqueId());
            player.teleport(ZenDaire.getInstance().getCacheManager().getLobbyLocation());
            player.getInventory().clear();
        }

        return false;
    }
}
