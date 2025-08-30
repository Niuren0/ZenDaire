package com.softepen.zenDaire.gui;

import com.softepen.zenDaire.ZenDaire;
import com.softepen.zenDaire.model.GameArena;
import com.softepen.zenDaire.model.ShopItem;
import com.softepen.zenDaire.util.ColorUtil;
import com.softepen.zenDaire.util.LangUtil;
import fr.mrmicky.fastinv.FastInv;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class GuiSupport extends FastInv {

    private final ZenDaire plugin;
    private final Player targetPlayer;
    private final Sound menuClickSound = Sound.valueOf(ZenDaire.getInstance().getCacheManager().getSounds().get("MENU_CLICK"));

    public GuiSupport(Player targetPlayer) {
        super(
                ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getInt("gui.support.size", 54),
                ColorUtil.hexColor(ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getString("gui.support.title", "&aDestek Marketi"))
        );

        this.plugin = ZenDaire.getInstance();
        this.targetPlayer = targetPlayer;
        
        Configuration config = plugin.getConfigurationManager().getMenuConfiguration().getConfiguration();
        ConfigurationSection supportSection = config.getConfigurationSection("gui.support");

        if (supportSection == null) {
            plugin.getLogger().warning("gui.support section not found in menu.yml!");
            return;
        }

        if (supportSection.isConfigurationSection("filler")) {
            ConfigurationSection fillerSection = supportSection.getConfigurationSection("filler");
            if (fillerSection != null && fillerSection.contains("slots")) {
                ItemStack fillerItem = new ItemBuilder(fillerSection.getString("type", "GRAY_STAINED_GLASS_PANE"))
                        .name(ColorUtil.hexColor(fillerSection.getString("name", " ")))
                        .build();
                
                for (int slot : fillerSection.getIntegerList("slots")) {
                    setItem(slot, fillerItem);
                }
            }
        }

        double multiplier = ZenDaire.getInstance().getConfig().getDouble("support-price-multiplier", 2.0);

        for (ShopItem item : plugin.getShopManager().getAllItems().values()) {
            ItemStack guiItem = item.toGuiItem().clone();
            ItemMeta meta = guiItem.getItemMeta();
            if (meta != null && meta.getLore() != null) {
                meta.setLore(ColorUtil.getColoredList(meta.getLore(),
                        "%price%", String.valueOf(item.getPrice() * multiplier)));
                guiItem.setItemMeta(meta);
            }
            
            setItem(item.getGuiSlot(), guiItem, event -> handleItemClick(event, item));
        }

        // Hedef oyuncu bilgisi
        if (supportSection.contains("target-info-slot")) {
            int infoSlot = supportSection.getInt("target-info-slot");
            ItemStack playerHead = new ItemBuilder("PLAYER_HEAD")
                    .name(ColorUtil.hexColor("&e" + targetPlayer.getName()))
                    .lore(ColorUtil.getColoredList(supportSection.getStringList("target-info-lore"),
                            "%player%", targetPlayer.getName()))
                    .build();
            setItem(infoSlot, playerHead);
        }
    }

    private void handleItemClick(InventoryClickEvent event, ShopItem shopItem) {
        if (!(event.getWhoClicked() instanceof Player supporter)) return;

        supporter.playSound(supporter.getLocation(), menuClickSound, 1f, 1f);

        double multiplier = ZenDaire.getInstance().getConfig().getDouble("support-price-multiplier", 2.0);
        double supportPrice = shopItem.getPrice() * multiplier;

        if (plugin.getEconomy() != null) {
            double balance = plugin.getEconomy().getBalance(supporter);
            if (balance < supportPrice) {
                supporter.sendMessage(LangUtil.getMessage("support.not-enough-money-support")
                        .replace("%price%", String.valueOf(supportPrice))
                        .replace("%balance%", String.valueOf(balance)));
                return;
            }

            if (!targetPlayer.isOnline()) {
                supporter.sendMessage(LangUtil.getMessage("support.target-player-offline"));
                return;
            }

            GameArena supporterArena = plugin.getArenaManager().getPlayerArena(supporter);
            GameArena targetArena = plugin.getArenaManager().getPlayerArena(targetPlayer);
            
            if (supporterArena == null || !supporterArena.equals(targetArena)) {
                supporter.sendMessage(LangUtil.getMessage("support.target-not-in-same-arena"));
                return;
            }

            plugin.getEconomy().withdrawPlayer(supporter, supportPrice);
            ItemStack supportItem = shopItem.toItemStack();
            
            if (targetPlayer.getInventory().firstEmpty() == -1) {
                targetPlayer.getWorld().dropItemNaturally(targetPlayer.getLocation(), supportItem);
                targetPlayer.sendMessage(LangUtil.getMessage("support.support-item-dropped")
                        .replace("%supporter%", supporter.getName()));
                supporter.sendMessage(LangUtil.getMessage("support.support-item-dropped-sender")
                        .replace("%target%", targetPlayer.getName()));
            } else {
                targetPlayer.getInventory().addItem(supportItem);
                targetPlayer.sendMessage(LangUtil.getMessage("support.support-item-received")
                        .replace("%supporter%", supporter.getName())
                        .replace("%item%", supportItem.getItemMeta().hasDisplayName() 
                                ? supportItem.getItemMeta().getDisplayName() 
                                : supportItem.getType().name()));
                supporter.sendMessage(LangUtil.getMessage("support.support-item-sent")
                        .replace("%target%", targetPlayer.getName())
                        .replace("%item%", supportItem.getItemMeta().hasDisplayName() 
                                ? supportItem.getItemMeta().getDisplayName() 
                                : supportItem.getType().name())
                        .replace("%price%", String.valueOf(supportPrice)));
            }
        }
    }

    private static class ItemBuilder {
        private final ItemStack item;

        public ItemBuilder(String material) {
            this.item = new ItemStack(Material.valueOf(material));
        }

        public ItemBuilder name(String name) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(name);
                item.setItemMeta(meta);
            }
            return this;
        }

        public ItemBuilder lore(java.util.List<String> lore) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            return this;
        }

        public ItemStack build() {
            return item;
        }
    }
}