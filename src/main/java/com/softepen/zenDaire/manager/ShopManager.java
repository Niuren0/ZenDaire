package com.softepen.zenDaire.manager;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.ShopItem;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;

import java.util.HashMap;
import java.util.Map;

public class ShopManager {
    private final Map<String, ShopItem> items;

    public ShopManager() {
        this.items = new HashMap<>();
    }

    public void loadItems() {
        items.clear();
        ConfigurationSection config = ZenDaire.getInstance().getConfigurationManager().getShopConfiguration().getConfiguration().getConfigurationSection("items");
        if (config == null) return;

        for (String itemId : config.getKeys(false)) {
            ConfigurationSection itemSection = config.getConfigurationSection(itemId);
            if (itemSection == null) continue;

            ShopItem item = new ShopItem(itemId);
            
            item.setType(Material.valueOf(itemSection.getString("type")));
            item.setAmount(itemSection.getInt("amount", 1));
            item.setPrice(itemSection.getDouble("price", 0.0));
            item.setDurability(itemSection.getInt("durability", 0));
            
            if (itemSection.contains("item-name")) {
                item.setItemName(itemSection.getString("item-name"));
            }
            
            if (itemSection.contains("item-lore")) {
                item.setItemLore(itemSection.getStringList("item-lore"));
            }

            if (itemSection.contains("gui-name")) {
                item.setGuiName(itemSection.getString("gui-name"));
            }
            
            if (itemSection.contains("gui-lore")) {
                item.setGuiLore(itemSection.getStringList("gui-lore"));
            }

            if (itemSection.contains("gui-slot")) {
                item.setGuiSlot(itemSection.getInt("gui-slot"));
            }

            if (itemSection.contains("enchants")) {
                for (String enchantString : itemSection.getStringList("enchants")) {
                    String[] parts = enchantString.split(":");
                    if (parts.length == 2) {
                        Enchantment enchant = Enchantment.getByName(parts[0]);
                        int level = Integer.parseInt(parts[1]);
                        if (enchant != null) {
                            item.getEnchants().put(enchant, level);
                        }
                    }
                }
            }

            items.put(itemId, item);
        }
    }

    public ShopItem getItem(String id) {
        return items.get(id);
    }

    public Map<String, ShopItem> getAllItems() {
        return new HashMap<>(items);
    }
}