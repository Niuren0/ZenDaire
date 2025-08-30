package com.softepen.zenDaire.gui;

import com.softepen.zenDaire.ZenDaire;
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

public class GuiShop extends FastInv {

    private final ZenDaire main;
    private final Sound menuClickSound = Sound.valueOf(ZenDaire.getInstance().getCacheManager().getSounds().get("MENU_CLICK"));

    public GuiShop() {
        super(
                ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getInt("gui.shop.size", 54),
                ColorUtil.hexColor(ZenDaire.getInstance().getConfigurationManager().getMenuConfiguration().getConfiguration().getString("gui.shop.title", "&aMarket"))
        );

        this.main = ZenDaire.getInstance();
        Configuration config = main.getConfigurationManager().getMenuConfiguration().getConfiguration();
        ConfigurationSection shopSection = config.getConfigurationSection("gui.shop");

        if (shopSection == null) {
            main.getLogger().warning("gui.shop section not found in menu.yml!");
            return;
        }

        if (shopSection.isConfigurationSection("filler")) {
            ConfigurationSection fillerSection = shopSection.getConfigurationSection("filler");
            if (fillerSection != null && fillerSection.contains("slots")) {
                ItemStack fillerItem = new ItemBuilder(fillerSection.getString("type", "GRAY_STAINED_GLASS_PANE"))
                        .name(ColorUtil.hexColor(fillerSection.getString("name", " ")))
                        .build();
                
                for (int slot : fillerSection.getIntegerList("slots")) {
                    setItem(slot, fillerItem);
                }
            }
        }

        for (ShopItem item : main.getShopManager().getAllItems().values()) {
            setItem(item.getGuiSlot(), item.toGuiItem(), event -> {
                handleItemClick(event, item);
            });
        }
    }

    private void handleItemClick(InventoryClickEvent event, ShopItem shopItem) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        player.playSound(player.getLocation(), menuClickSound, 1f, 1f);
        
        if (main.getEconomy() != null) {
            double balance = main.getEconomy().getBalance(player);
            if (balance < shopItem.getPrice()) {
                player.sendMessage(LangUtil.getMessage("market.not-enough-money")
                        .replace("%price%", String.valueOf(shopItem.getPrice()))
                        .replace("%balance%", String.valueOf(balance))
                        .replace("%name%", shopItem.getGuiName())

                );
                return;
            }

            main.getEconomy().withdrawPlayer(player, shopItem.getPrice());
            ItemStack boughtItem = shopItem.toItemStack();
            
            if (player.getInventory().firstEmpty() == -1) {
                player.getWorld().dropItemNaturally(player.getLocation(), boughtItem);
                player.sendMessage(LangUtil.getMessage("market.inventory-full-item-dropped"));
            } else {
                player.getInventory().addItem(boughtItem);
                player.sendMessage(LangUtil.getMessage("market.item-bought")
                        .replace("%item%", boughtItem.getItemMeta().hasDisplayName() 
                                ? boughtItem.getItemMeta().getDisplayName() 
                                : boughtItem.getType().name())
                        .replace("%price%", String.valueOf(shopItem.getPrice())));
            }
        } else {
            main.getLogger().warning("Vault economy not found! Shop transactions are disabled.");
            player.sendMessage(LangUtil.getMessage("market.shop-disabled"));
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

        public ItemStack build() {
            return item;
        }
    }
}