package org.infusedpvp.features.types.partneritems;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.beans.ConstructorProperties;

import net.minecraft.server.v1_8_R3.EntityWitch;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftWitch;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class PartnerItemsListener implements Listener {
    private final PartnerItemFeature partnerItemFeature;

    @ConstructorProperties({"partnerItemFeature"})
    public PartnerItemsListener(PartnerItemFeature partnerItemFeature) {
        this.partnerItemFeature = partnerItemFeature;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        ItemStack itemStack = event.getItem();
        if (itemStack == null || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName())
            return;
        NBTItem test = new NBTItem(itemStack);
        if (!test.hasKey("partnerItem"))
            return;
        String itemName = test.getString("partnerItem");
        if (itemName == null)
            return;
        PartnerItem partnerItem = this.partnerItemFeature.getManager().getByName(itemName);
        if (partnerItem == null || !partnerItem.isValidAction(event.getAction()))
            return;
        Player player = event.getPlayer();
        if (event.getPlayer().getWorld().getName().contains("sn"))
            return;
        if (!(partnerItem instanceof org.infusedpvp.features.types.partneritems.items.GrapplerItem) && !(partnerItem instanceof org.infusedpvp.features.types.partneritems.items.SuperPearlItem))
            event.setCancelled(true);
        if (!LocUtil.canPvp(player, player.getLocation())) {
            player.sendMessage(this.partnerItemFeature.prefix("&cYou cannot use these items in non-PvP regions."));
            return;
        }
        if (partnerItem.tryCooldown(player) && partnerItem.performAbility(player, event)) {
            partnerItem.applyCooldown(player);
            if (itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
                player.setItemInHand(itemStack);
            } else {
                player.setItemInHand(null);
            }
        }
        player.updateInventory();
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getEntityType() == EntityType.WITCH) {
            CraftWitch craftWitch = (CraftWitch) event.getEntity();
            EntityWitch witch = craftWitch.getHandle();
            witch.goalSelector.a();
            witch.targetSelector.a();
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        this.partnerItemFeature.getManager().getGlobalCooldowns().remove(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        this.partnerItemFeature.getManager().getGlobalCooldowns().remove(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteractRandomItem(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action == Action.PHYSICAL)
            return;
        ItemStack itemStack = event.getItem();
        if (itemStack == null || !this.partnerItemFeature.getManager().isRandomItem(itemStack))
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        switch (action) {
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
                Bukkit.dispatchCommand(player, "partneritems");
                break;
            case RIGHT_CLICK_AIR:
            case RIGHT_CLICK_BLOCK:
                if (itemStack.getAmount() > 1) {
                    itemStack.setAmount(itemStack.getAmount() - 1);
                    player.setItemInHand(itemStack);
                } else {
                    player.setItemInHand(null);
                }
                player.updateInventory();
                RunnableBuilder.bind(() -> {
                    PartnerItem partnerItem = this.partnerItemFeature.getManager().getRandomItem();
                    InvUtil.addItems(player, partnerItem.getItem());
                    player.sendMessage(this.partnerItemFeature.prefix("You've received the {0} &7Partner Item!", partnerItem.getDisplayName()));
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
                }).runSync();
                break;
        }
    }
}


