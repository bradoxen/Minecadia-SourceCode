package org.infusedpvp.features.types.gold.listener;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.gold.GoldShopFeature;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class GoldVoucherListener implements Listener {
    private final GoldShopFeature feature;

    public GoldVoucherListener(GoldShopFeature feature) {
        this.feature = feature;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        if (itemStack == null || itemStack.getType() != Material.GOLD_INGOT)
            return;
        NBTItem item = new NBTItem(itemStack);
        if (!item.hasKey("goldAmount"))
            return;
        event.setCancelled(true);
        int gold = item.getInteger("goldAmount");
        if (gold > 100000) {
            player.sendMessage(this.feature.prefix("&cUnfortunately your item has been invalidated, please contact staff."));
            player.setItemInHand(null);
            player.getInventory().removeItem(itemStack);
            player.updateInventory();
            return;
        }
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        profile.setGold(profile.getGold() + gold);
        if (itemStack.getAmount() <= 1) {
            player.getInventory().removeItem(itemStack);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
        player.sendMessage(this.feature.prefix("You have redeemed {0}⛃.", gold));
    }
}


