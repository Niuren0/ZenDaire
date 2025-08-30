package com.softepen.zenDaire.model;

import lombok.Data;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import com.softepen.zenDaire.util.ColorUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class ShopItem {
    private String id;
    private Material type;
    private int amount;
    private double price;
    private int durability;
    private String itemName;
    private List<String> itemLore;
    private String guiName;
    private List<String> guiLore;
    private Map<Enchantment, Integer> enchants;
    private int guiSlot;

    public ShopItem(String id) {
        this.id = id;
        this.amount = 1;
        this.enchants = new HashMap<>();
        this.itemLore = new ArrayList<>();
        this.guiLore = new ArrayList<>();
    }

    public ItemStack toItemStack() {
        ItemStack item = new ItemStack(type, amount);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            if (itemName != null && !itemName.isEmpty()) {
                meta.setDisplayName(ColorUtil.hexColor(itemName));
            }
            
            if (!itemLore.isEmpty()) {
                List<String> coloredLore = new ArrayList<>();
                for (String line : itemLore) {
                    coloredLore.add(ColorUtil.hexColor(line));
                }
                meta.setLore(coloredLore);
            }
            
            item.setItemMeta(meta);
        }
        
        if (durability > 0) {
            item.setDurability((short) (item.getType().getMaxDurability() - durability));
        }
        
        if (!enchants.isEmpty()) {
            item.addUnsafeEnchantments(enchants);
        }
        
        return item;
    }

    public ItemStack toGuiItem() {
        ItemStack item = new ItemStack(type, amount);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            if (guiName != null && !guiName.isEmpty()) {
                meta.setDisplayName(ColorUtil.hexColor(guiName));
            }
            
            if (!guiLore.isEmpty()) {
                List<String> processedLore = new ArrayList<>();
                for (String line : guiLore) {
                    String processedLine = line
                            .replace("%price%", String.valueOf(price))
                            .replace("%amount%", String.valueOf(amount));
                    processedLore.add(ColorUtil.hexColor(processedLine));
                }
                meta.setLore(processedLore);
            }
            
            item.setItemMeta(meta);
        }
        
        return item;
    }
}