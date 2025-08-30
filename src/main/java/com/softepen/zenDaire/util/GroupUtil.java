package com.softepen.zenDaire.util;

import com.softepen.zenDaire.ZenDaire;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GroupUtil {

    public static String getPlayerGroup(Player player, String section) {
        String path = "";

        if (section.equals("win")) path = "player-win-commands";
        else if (section.equals("kill")) path = "player-kill-commands";
        else return "default";

        List<Map<?, ?>> groups = ZenDaire.getInstance().getConfig().getMapList(path);

        String selectedGroup = "default";

        for (Map<?, ?> groupEntry : groups) {
            String group = (String) groupEntry.get("group");
            String permission = (String) groupEntry.get("permission");

            if (permission == null || permission.isEmpty()) {
                selectedGroup = group;
                continue;
            }

            if (player.hasPermission(permission)) {
                selectedGroup = group;
                break;
            }
        }

        return selectedGroup;
    }

    public static List<String> getGroupCommands(String group, String section) {
        String path = "";

        if (section.equals("win")) path = "player-win-commands";
        else if (section.equals("kill")) path = "player-kill-commands";
        else return Collections.emptyList();

        List<Map<?, ?>> groups = ZenDaire.getInstance().getConfig().getMapList(path);

        for (Map<?, ?> groupEntry : groups) {
            String g = (String) groupEntry.get("group");
            if (g.equalsIgnoreCase(group)) {
                return (List<String>) groupEntry.get("commands");
            }
        }

        return Collections.emptyList();
    }
}
