package com.softepen.zenDaire.listener;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.SpecialItem;
import com.softepen.zenDaire.util.LangUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class SpecialItemsListener implements Listener {

    @EventHandler
    public void onItemUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null || item.getType().isAir()) return;

        for (SpecialItem specialItem : ZenDaire.getInstance().getCacheManager().getSpecialItems()) {
            if (item.getType() == specialItem.getMaterial()) {

                player.addPotionEffect(new PotionEffect(
                        specialItem.getEffectType(),
                        specialItem.getDuration() * 20,
                        specialItem.getAmplifier(),
                        true,
                        true
                ));

                player.playSound(player.getLocation(), specialItem.getSound(), 1f, 1f);

                player.sendMessage(
                        LangUtil.getMessage("special-items.effect-given")
                                .replace("%duration%", String.valueOf(specialItem.getDuration()))
                                .replace("%effect%", specialItem.getName())
                                .replace("%amplifier%", String.valueOf(specialItem.getAmplifier())));

                ItemStack handItem = player.getInventory().getItemInMainHand();
                if (handItem.getAmount() > 1) {
                    handItem.setAmount(handItem.getAmount() - 1);
                } else {
                    player.getInventory().setItemInMainHand(null);
                }

                event.setCancelled(true);
                return;
            }
        }
    }
}
