package org.infusedpvp.features.types.clickitems;

import com.infusedpvp.commons.nbt.NBTItem;

import java.beans.ConstructorProperties;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ClickItemListener implements Listener {
    private final ClickItemFeature clickItemFeature;

    @ConstructorProperties({"clickItemFeature"})
    public ClickItemListener(ClickItemFeature clickItemFeature) {
        this.clickItemFeature = clickItemFeature;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action == Action.PHYSICAL)
            return;
        ItemStack itemStack = event.getItem();
        if (itemStack == null || itemStack.getType() == Material.AIR)
            return;
        String itemName = new NBTItem(itemStack).getString("clickItem");
        if (itemName == null)
            return;
        ClickItem clickItem = this.clickItemFeature.getByName(itemName);
        if (clickItem == null)
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (clickItem.onClick(player, itemStack, action) && clickItem.remove())
            if (itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
                player.setItemInHand(itemStack);
            } else {
                player.setItemInHand(null);
            }
        player.updateInventory();
    }
}


