package org.infusedpvp.commons.utils.inventory.content;

import org.bukkit.entity.Player;

public interface InventoryProvider {
   void init(Player var1, InventoryContents var2);

   default void update(Player player, InventoryContents contents) {
   }
}
