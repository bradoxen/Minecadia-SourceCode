package org.infusedpvp.features.types.itemcf;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.itemcf.data.ItemFlipItem;
import org.infusedpvp.features.types.itemcf.data.ItemFlipWager;

public class ItemFlipListener implements Listener {
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemFlipWager wager = ItemFlipWager.getActiveWager(player);
        if (wager == null)
            return;
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR)
            return;
        int rawSlot = event.getRawSlot();
        Player playerOne = wager.getPlayerOne();
        boolean isPlayerOne = player.getUniqueId().equals(playerOne.getUniqueId());
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top == null || !(top.getHolder() instanceof ItemFlipWager))
            return;
        if (rawSlot == 0 && (clicked.getItemMeta().equals(ItemFlipItem.ACCEPT_BUTTON.getItemMeta()) || clicked.getItemMeta().equals(ItemFlipItem.ACCEPTED_BUTTON.getItemMeta()))) {
            boolean ready = clicked.getItemMeta().equals(ItemFlipItem.ACCEPT_BUTTON.getItemMeta());
            if (isPlayerOne) {
                wager.setOneReady(ready);
            } else {
                wager.setTwoReady(ready);
            }
            Inventory topTwo = (isPlayerOne ? wager.getPlayerTwo() : wager.getPlayerOne()).getOpenInventory().getTopInventory();
            if (ready) {
                ItemStack accepted = new ItemBuilder(ItemFlipItem.ACCEPTED_BUTTON).amount(5);
                top.setItem(0, accepted);
                topTwo.setItem(8, accepted);
            } else {
                wager.setOneReady(false);
                wager.setTwoReady(false);
                top.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
                topTwo.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
                top.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
                topTwo.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
            }
            (isPlayerOne ? wager.getPlayerTwo() : wager.getPlayerOne()).updateInventory();
        } else if (rawSlot >= top.getSize()) {
            int slot = wager.getNextEmptySlot(player);
            if (slot != -1) {
                if (isPlayerOne) {
                    wager.getItemsOne().put(slot, clicked);
                } else {
                    wager.getItemsTwo().put(slot, clicked);
                }
                wager.update();
                event.setCurrentItem(new ItemStack(Material.AIR));
                unready(wager, top);
            }
        } else if (wager.isOnSelfSide(rawSlot)) {
            InvUtil.addItems(player, clicked);
            if (isPlayerOne) {
                wager.getItemsOne().remove(rawSlot);
            } else {
                wager.getItemsTwo().remove(rawSlot);
            }
            wager.update();
            unready(wager, top);
        }
        player.updateInventory();
    }

    private void unready(ItemFlipWager wager, Inventory top) {
        wager.setPlayerOneReady(false);
        wager.setPlayerTwoReady(false);
        top.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
        top.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
        Player playerTwo = wager.getPlayerTwo();
        Inventory topTwo = playerTwo.getOpenInventory().getTopInventory();
        topTwo.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
        topTwo.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
        playerTwo.updateInventory();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        ItemFlipWager wager = ItemFlipWager.getActiveWager(player);
        if (player.hasMetadata("transfer")) {
            player.removeMetadata("transfer", FeaturesPlugin.getInstance());
            return;
        }
        if (wager == null)
            return;
        if (wager.isReady())
            return;
        wager.cancel();
        wager.sendMessage("&cWager cancelled.");
    }
}


