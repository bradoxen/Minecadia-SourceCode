package org.infusedpvp.features.types.xpbottle;

import com.earth2me.essentials.craftbukkit.SetExpFix;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.beans.ConstructorProperties;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.lootbags.utils.LootBagUtils;

public class BottleListener implements Listener {
    private final XPBottleFeature XPBottleFeature;

    @ConstructorProperties({"bottleSystem"})
    public BottleListener(XPBottleFeature xPBottleFeature) {
        this.XPBottleFeature = xPBottleFeature;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        if (itemStack == null || itemStack.getType() != Material.EXP_BOTTLE)
            return;
        boolean isBottleBasedOnNBT = new NBTItem(itemStack).getBoolean("xpbottle");
        if (!isBottleBasedOnNBT)
            return;
        if (LootBagUtils.isLootBag(itemStack))
            return;
        event.setCancelled(true);
        int xpValue = this.XPBottleFeature.getXpAmount(itemStack);
        if (xpValue > 10000000) {
            player.sendMessage(this.XPBottleFeature.prefix("&cUnfortunately your item has been invalidated, please contact staff."));
            player.setItemInHand(null);
            player.getInventory().removeItem(itemStack);
            player.updateInventory();
            return;
        }
        SetExpFix.setTotalExperience(player, SetExpFix.getTotalExperience(player) + xpValue);
        if (itemStack.getAmount() <= 1) {
            player.getInventory().removeItem(itemStack);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
        player.sendMessage(this.XPBottleFeature.prefix("You redeemed &a" + xpValue + " &7XP."));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();
        if (itemStack == null || itemStack.getType() != Material.EXP_BOTTLE)
            return;
        if (!itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName())
            return;
        if (!itemStack.getItemMeta().getDisplayName().equals(this.XPBottleFeature.getItemDisplay()))
            return;
        event.setCancelled(true);
        int xpValue = this.XPBottleFeature.getXpAmount(itemStack) * itemStack.getAmount();
        SetExpFix.setTotalExperience(player, SetExpFix.getTotalExperience(player) + xpValue);
        player.setItemInHand(null);
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
        player.sendMessage(this.XPBottleFeature.prefix("You redeemed &a" + xpValue + " &7XP."));
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory())
            return;
        Player player = event.getEntity();
        int amount = SetExpFix.getTotalExperience(player);
        if (amount <= 0)
            return;
        ItemStack itemStack = this.XPBottleFeature.getBottle(amount, player.getName());
        event.getDrops().add(itemStack);
    }
}


