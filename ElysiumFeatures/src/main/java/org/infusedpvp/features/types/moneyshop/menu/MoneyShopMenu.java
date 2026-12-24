package org.infusedpvp.features.types.moneyshop.menu;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.moneyshop.MoneyShopFeature;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.modules.utils.ItemUtil;

public class MoneyShopMenu implements InventoryProvider {
    private final SmartInventory inventory = SmartInventory.builder().title(StringUtil.color("&8Money Shop")).size(6, 9).id("moneyshop").clickable(false).provider(this).build();

    public SmartInventory getInventory() {
        return this.inventory;
    }

    public void init(Player player, InventoryContents contents) {
        List<Reward> rewards = FeatureManager.getInstance().getByClass(MoneyShopFeature.class).getRewards().getRewards();
        ItemBuilder wrap = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(7);
        contents.fillBorders(ClickableItem.empty(wrap));
        for (Reward reward : rewards) {
            ItemBuilder builder = new ItemBuilder(reward.getItemStack().clone());
            builder.lore("");
            builder.lore("&A&lCOST &f" + StringUtil.formatMoney(reward.getCost()));
            builder.lore("");
            builder.lore("&7Click here to purchase this item.");
            contents.add(ClickableItem.of(builder, event -> {
                event.setCancelled(true);
                if (event.isLeftClick()) {
                    if (reward.getCost() <= 0) {
                        player.sendMessage(FeatureManager.getInstance().getByClass(MoneyShopFeature.class).prefix("&7You have successfully purchased " + ItemUtil.getDisplayName(reward.getItemStack()) + " &7for &a" + StringUtil.formatMoney(reward.getCost()) + "&7."));
                        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.25F);
                        reward.handleGive(player);
                        return;
                    }
                    if (CommonsPlugin.getInstance().getEconomy().getBalance(player) < reward.getCost()) {
                        player.sendMessage(FeatureManager.getInstance().getByClass(MoneyShopFeature.class).prefix("&cYou do not have enough money to purchase this item."));
                        return;
                    }
                    CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, reward.getCost());
                    player.sendMessage(FeatureManager.getInstance().getByClass(MoneyShopFeature.class).prefix("You have successfully purchased " + ItemUtil.getDisplayName(reward.getItemStack()) + " &7for &a" + StringUtil.formatMoney(reward.getCost()) + "&7."));
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.25F);
                    reward.handleGive(player);
                }
            }));
        }
    }
}


