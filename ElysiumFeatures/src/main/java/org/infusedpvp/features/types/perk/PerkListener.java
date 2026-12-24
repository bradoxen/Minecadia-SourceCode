package org.infusedpvp.features.types.perk;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.perk.data.PerkType;
import org.infusedpvp.features.types.perk.data.RankType;

public class PerkListener implements Listener {
    private final PerkFeature perkFeature;

    @ConstructorProperties({"perkSystem"})
    public PerkListener(PerkFeature perkFeature) {
        this.perkFeature = perkFeature;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT"))
            return;
        ItemStack itemStack = event.getItem();
        if (!isPerk(itemStack))
            return;
        PerkType perk = getPerk(itemStack);
        if (perk == null)
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (perk.givePermissionToPlayer(null, player, true)) {
            if (itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
                player.setItemInHand(itemStack);
            } else {
                player.setItemInHand(null);
            }
            player.updateInventory();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRank(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT"))
            return;
        ItemStack itemStack = event.getItem();
        if (!isRank(itemStack))
            return;
        RankType rank = getRank(itemStack);
        if (rank == null)
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!player.hasPermission("group." + rank.getInternalName().toLowerCase())) {
            if (itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
            } else {
                player.setItemInHand(null);
            }
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " group add " + rank.getInternalName());
            player.sendMessage(this.perkFeature.prefixRank("&aYou have successfully &nunlocked&a the " + rank.getDisplayName() + "&a Rank!"));
            return;
        }
        player.sendMessage(this.perkFeature.prefixRank("You already have access to the {0}&7 Rank!", rank.getDisplayName()));
        player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1.0F, 1.0F);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack hand = event.getItemInHand();
        if (isRank(hand))
            event.setCancelled(true);
    }

    private boolean isRank(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR)
            return false;
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("rankType");
    }

    private boolean isPerk(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR)
            return false;
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("perk");
    }

    private PerkType getPerk(ItemStack itemStack) {
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("perk") ? this.perkFeature.getPerk(item.getString("perk")) : null;
    }

    private RankType getRank(ItemStack itemStack) {
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("rankType") ? this.perkFeature.getRank(item.getString("rankType")) : null;
    }
}


