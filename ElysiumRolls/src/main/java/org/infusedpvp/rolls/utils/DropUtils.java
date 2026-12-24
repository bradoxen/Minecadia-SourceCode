package org.infusedpvp.rolls.utils;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.SerializedItemStack;

public class DropUtils {
   public static void giveOrDropProtectedItem(Player player, ItemStack item) {
      if (player.getInventory().firstEmpty() != -1) {
         player.getInventory().addItem(new ItemStack[]{item});
      } else {
         CollectionItem collectionItem = new CollectionItem(CollectionType.MISCELLANEOUS, System.currentTimeMillis(), (new SerializedItemStack(item)).get());
         BinPlugin.getInstance().getBinManager().addItem(player, collectionItem);
         PlayerUtils.playSound(player, Sound.CHICKEN_EGG_POP, 1.0F);
      }
   }
}
