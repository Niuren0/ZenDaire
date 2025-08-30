package com.softepen.zenDaire.command;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.gui.GuiShop;
import com.softepen.zenDaire.manager.ArenaManager;
import com.softepen.zenDaire.manager.CacheManager;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.GamePhase;
import com.softepen.zenDaire.model.GameState;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CommandShop implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(sender instanceof Player player){
            ArenaManager arenaManager = ZenDaire.getInstance().getArenaManager();
            CacheManager cacheManager = ZenDaire.getInstance().getCacheManager();

            if(!arenaManager.isInArena(player)){
                player.sendMessage(LangUtil.getMessage("arena.not-in-arena"));
                return true;
            }

            GameArena arena = arenaManager.getPlayerArena(player);
            if (arena.getState() != GameState.PLAYING) {
                player.sendMessage(LangUtil.getMessage("arena.not-in-arena"));
                return true;
            }

            if(cacheManager.getTeamSelectCache().containsKey(player.getUniqueId())){
                player.sendMessage(LangUtil.getMessage("arena.not-in-arena"));
                return true;
            }
            new GuiShop().open(player);
        }
        return false;
    }
}
