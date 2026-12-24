package org.infusedpvp.features.types.trades;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.trades.data.Trade;
import org.infusedpvp.features.types.trades.data.TradeItem;

public class TradeListener implements Listener {
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Trade trade = Trade.getActiveTrade(player);

        if (trade == null)
            return;

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();

        if (clicked == null || clicked.getType() == Material.AIR)
            return;

        int rawSlot = event.getRawSlot();
        Player playerOne = trade.getPlayerOne();

        boolean isPlayerOne = player.getUniqueId().equals(playerOne.getUniqueId());
        Inventory top = player.getOpenInventory().getTopInventory();

        if (top == null || !(top.getHolder() instanceof Trade))
            return;

        if (rawSlot == 0 && (clicked.getItemMeta().equals(TradeItem.ACCEPT_BUTTON.getItemMeta()) || clicked.getItemMeta().equals(TradeItem.ACCEPTED_BUTTON.getItemMeta()))) {
            boolean ready = clicked.getItemMeta().equals(TradeItem.ACCEPT_BUTTON.getItemMeta());

            if (isPlayerOne) {
                trade.setOneReady(ready);
            } else {
                trade.setTwoReady(ready);
            }

            Inventory topTwo = (isPlayerOne ? trade.getPlayerTwo() : trade.getPlayerOne()).getOpenInventory().getTopInventory();

            if (ready) {
                ItemStack accepted = new ItemBuilder(TradeItem.ACCEPTED_BUTTON).amount(5);
                top.setItem(0, accepted);
                topTwo.setItem(8, accepted);
            } else {
                trade.setOneReady(false);
                trade.setTwoReady(false);

                top.setItem(0, TradeItem.ACCEPT_BUTTON);
                topTwo.setItem(8, TradeItem.ACCEPT_BUTTON);
                top.setItem(8, TradeItem.ACCEPT_BUTTON);
                topTwo.setItem(0, TradeItem.ACCEPT_BUTTON);
            }
            (isPlayerOne ? trade.getPlayerTwo() : trade.getPlayerOne()).updateInventory();

        } else if (rawSlot >= top.getSize()) {
            int slot = trade.getNextEmptySlot(player);

            if (slot != -1) {
                if (isPlayerOne) {
                    trade.getItemsOne().put(slot, clicked);
                } else {
                    trade.getItemsTwo().put(slot, clicked);
                }
                trade.update();
                event.setCurrentItem(new ItemStack(Material.AIR));
                unready(trade, top);
            }
        } else if (trade.isOnSelfSide(rawSlot)) {
            InvUtil.addItems(player, clicked);

            if (isPlayerOne) {
                trade.getItemsOne().remove(rawSlot);
            } else {
                trade.getItemsTwo().remove(rawSlot);
            }

            trade.update();
            unready(trade, top);
        }
        player.updateInventory();
    }

    private void unready(Trade wager, Inventory top) {
        wager.setPlayerOneReady(false);
        wager.setPlayerTwoReady(false);

        top.setItem(0, TradeItem.ACCEPT_BUTTON);
        top.setItem(8, TradeItem.ACCEPT_BUTTON);

        Player playerTwo = wager.getPlayerTwo();
        Inventory topTwo = playerTwo.getOpenInventory().getTopInventory();

        topTwo.setItem(0, TradeItem.ACCEPT_BUTTON);
        topTwo.setItem(8, TradeItem.ACCEPT_BUTTON);

        playerTwo.updateInventory();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Trade wager = Trade.getActiveTrade(player);

        if (player.hasMetadata("transfer")) {
            player.removeMetadata("transfer", FeaturesPlugin.getInstance());
            return;
        }

        if (wager == null)
            return;

        if (wager.isReady())
            return;

        wager.cancel();
        wager.sendMessage("&Trade cancelled.");
    }
}


