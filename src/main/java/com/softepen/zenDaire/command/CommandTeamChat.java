package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GameTeam;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.softepen.zenDaire.ZenDaire.teamChatMap;

public class CommandTeamChat implements CommandExecutor {

    private final ZenDaire plugin;

    public CommandTeamChat() {
        this.plugin = ZenDaire.getInstance();
    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(LangUtil.getMessage("only-players"));
            return true;
        }

        ArenaManager arenaManager = plugin.getArenaManager();

        GameArena arena = arenaManager.getPlayerArena(player);
        if (arena == null) {
            player.sendMessage(LangUtil.getMessage("arena.not-in-arena"));
            return true;
        }

        GameTeam team = arenaManager.getPlayerTeam(player);
        if (team == null) {
            player.sendMessage(LangUtil.getMessage("team.not-in-team"));
            return true;
        }

        if (teamChatMap.getOrDefault(player.getUniqueId(), false)) {
            teamChatMap.put(player.getUniqueId(), false);
            player.sendMessage(LangUtil.getMessage("team.team-chat-disabled"));
            return true;
        }

        teamChatMap.put(player.getUniqueId(), true);
        player.sendMessage(LangUtil.getMessage("team.team-chat-enabled"));

        return true;
    }

}