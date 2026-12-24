package org.infusedpvp.features.types.trades.task;


import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.types.trades.data.Trade;
import org.infusedpvp.features.types.trades.data.TradeItem;

import java.util.Iterator;

public class TradeTask implements Runnable {
    public void run() {
        Iterator<Trade> it = Trade.trades.iterator();
        while (it.hasNext()) {
            Trade trade = it.next();
            Player playerOne = trade.getPlayerOne();
            Player playerTwo = trade.getPlayerTwo();

            Inventory topOne = playerOne.getOpenInventory().getTopInventory();
            Inventory topTwo = playerTwo.getOpenInventory().getTopInventory();

            if (topOne == null || !(topOne.getHolder() instanceof Trade)) {
                trade.close(false);
                it.remove();

                continue;
            }

            if (topTwo == null || !(topTwo.getHolder() instanceof Trade)) {
                trade.close(false);
                it.remove();

                continue;
            }

            if (trade.isReady()) {
                int amount = topOne.getItem(0).getAmount() - 1;
                if (amount == 0) {
                    it.remove();
                    trade.completeTrade();
                    continue;
                }

                ItemStack accepted = new ItemBuilder(TradeItem.ACCEPTED_BUTTON).amount(amount);

                topOne.setItem(0, accepted);
                topOne.setItem(8, accepted);
                topTwo.setItem(0, accepted);
                topTwo.setItem(8, accepted);

                trade.getPlayerOne().updateInventory();
                trade.getPlayerTwo().updateInventory();

                continue;
            }

            trade.getPlayerOne().updateInventory();
            trade.getPlayerTwo().updateInventory();
        }
    }
}


 