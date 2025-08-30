package com.softepen.zenDaire.util;

import com.softepen.zenDaire.ZenDaire;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class LangUtil {

    public static String getMessage(String key) {
        String prefix = ZenDaire.getInstance().getConfigurationManager().getLangConfiguration().getConfiguration().getString("prefix");
        String message = ZenDaire.getInstance().getConfigurationManager().getLangConfiguration().getConfiguration().getString(key);

        if (message == null) return key;

        if (prefix != null) message = message.replace("%prefix%", prefix);

        return ColorUtil.hexColor(message);
    }

    public static void sendClickableMessage(Player player, String input, String cmd) {
        TextComponent message = new TextComponent(ColorUtil.hexColor(input));
        message.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, cmd));
        player.spigot().sendMessage(message);
    }
}
