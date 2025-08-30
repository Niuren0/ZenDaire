package com.softepen.zenDaire.model;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;

@Getter
public class Loot {

    private String name;
    private double chance;
    private ItemStack item;

    public Loot(ItemStack item, String name, double chance) {
        this.item = item;
        this.name = name;
        this.chance = chance;
    }

}
