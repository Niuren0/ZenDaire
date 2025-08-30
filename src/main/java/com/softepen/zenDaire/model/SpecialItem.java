package com.softepen.zenDaire.model;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;

@Getter
public class SpecialItem {

    private Material material;
    private PotionEffectType effectType;
    private int duration;
    private int amplifier;
    private String name;
    private Sound sound;

    public SpecialItem(Material material, PotionEffectType effectType, int duration, int amplifier, String name, Sound sound) {
        this.material = material;
        this.effectType = effectType;
        this.duration = duration;
        this.amplifier = amplifier;
        this.name = name;
        this.sound = sound;
    }
}
