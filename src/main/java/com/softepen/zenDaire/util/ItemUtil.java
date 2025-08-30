package com.softepen.zenDaire.util;

import com.softepen.zenDaire.ZenDaire;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class ItemUtil {
    public static void clearInventoryExceptTeamSelect(Player player) {
        ItemStack teamSelectItem = ZenDaire.getInstance().getCacheManager().getTeamSelectItem();

        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack current = inv.getItem(i);
            if (current == null) continue;

            if (current.equals(teamSelectItem)) continue;

            inv.setItem(i, null);
        }
    }
}
