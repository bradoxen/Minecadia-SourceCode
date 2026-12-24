package org.infusedpvp.features.types.itemcf.task;

import java.util.Iterator;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.types.itemcf.data.ItemFlipItem;
import org.infusedpvp.features.types.itemcf.data.ItemFlipWager;

public class ItemFlipTask implements Runnable {
    public void run() {
        Iterator<ItemFlipWager> it = ItemFlipWager.wagers.iterator();
        while (it.hasNext()) {
            ItemFlipWager wager = it.next();
            Player playerOne = wager.getPlayerOne();
            Player playerTwo = wager.getPlayerTwo();
            Inventory topOne = playerOne.getOpenInventory().getTopInventory();
            Inventory topTwo = playerTwo.getOpenInventory().getTopInventory();
            if (topOne == null || !(topOne.getHolder() instanceof ItemFlipWager)) {
                wager.close(false);
                it.remove();
                continue;
            }
            if (topTwo == null || !(topTwo.getHolder() instanceof ItemFlipWager)) {
                wager.close(false);
                it.remove();
                continue;
            }
            if (wager.isReady()) {
                int amount = topOne.getItem(0).getAmount() - 1;
                if (amount == 0) {
                    it.remove();
                    wager.startAnimation();
                    wager.getPlayerOne().playSound(playerOne.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    wager.getPlayerTwo().playSound(wager.getPlayerTwo().getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    continue;
                }
                ItemStack accepted = new ItemBuilder(ItemFlipItem.ACCEPTED_BUTTON).amount(amount);
                topOne.setItem(0, accepted);
                topOne.setItem(8, accepted);
                topTwo.setItem(0, accepted);
                topTwo.setItem(8, accepted);
                wager.getPlayerOne().updateInventory();
                wager.getPlayerTwo().updateInventory();
                wager.getPlayerOne().playSound(playerOne.getLocation(), Sound.NOTE_PLING, 2.0F, 2.0F);
                wager.getPlayerTwo().playSound(wager.getPlayerTwo().getLocation(), Sound.NOTE_PLING, 2.0F, 2.0F);
                continue;
            }
            wager.getPlayerOne().updateInventory();
            wager.getPlayerTwo().updateInventory();
        }
    }
}


 