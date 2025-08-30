package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.gui.GuiArenaSelect;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandSelect implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = (Player) sender;
        if(ZenDaire.getInstance().getArenaManager().isInArena(player)){
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return true;
        }

        if(ZenDaire.getInstance().getCacheManager().getTeamSelectCache().containsKey(player.getUniqueId())){
            player.sendMessage(LangUtil.getMessage("arena.already-in-arena"));
            return true;
        }

        new GuiArenaSelect().open((Player) sender);
        return false;
    }
}
