package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.gui.GuiSupport;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CommandSupport implements CommandExecutor, TabCompleter {

    private final ZenDaire plugin;

    public CommandSupport() {
        this.plugin = ZenDaire.getInstance();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(LangUtil.getMessage("only-players"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(LangUtil.getMessage("support.support-usage"));
            return true;
        }

        Player targetPlayer = Bukkit.getPlayer(args[0]);
        if (targetPlayer == null || !targetPlayer.isOnline()) {
            player.sendMessage(LangUtil.getMessage("support.target-player-not-found")
                    .replace("%player%", args[0]));
            return true;
        }

        if (player.equals(targetPlayer)) {
            player.sendMessage(LangUtil.getMessage("support.cannot-support-self"));
            return true;
        }

        GameArena targetArena = plugin.getArenaManager().getPlayerArena(targetPlayer);
        if (targetArena == null) {
            player.sendMessage(LangUtil.getMessage("support.target-not-in-arena")
                    .replace("%player%", targetPlayer.getName()));
            return true;
        }

        World targetWorld = targetArena.getMainLocation().getWorld();
        if (targetWorld == null) {
            player.sendMessage(LangUtil.getMessage("arena.invalid-arena-world"));
            return true;
        }

        new GuiSupport(targetPlayer).open(player);
        return true;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player) || args.length != 1) {
            return new ArrayList<>();
        }

        return player.getWorld().getPlayers().stream()
                .filter(p -> p != null &&
                        !p.equals(player) &&
                        p.getGameMode() != GameMode.SPECTATOR)
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
    }

}