package org.infusedpvp.enchants.item.scroll;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

public class RenameScroll {
  public static String METADATA_PENDING = "renaming_pending";
  
  public static String METADATA_CONFIRMING = "renaming_confirming";
  
  private static final Material BOOK_MATERIAL = Material.NAME_TAG;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &b&lRename Scroll &8«");
  
  public static ItemStack getRenameScroll() {
    return new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME).lore("", "&fUse this scroll to rename any item", "&fof your choosing.", " ", "&7&oRight click me to begin the", "&7&orenaming process.", " ");
  }
  
  public static boolean isRenameScroll(ItemStack itemStack) {
    return (itemStack != null && itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(0).equals(" ")));
  }
  
  public static boolean isPending(Player player) {
    return player.hasMetadata("renaming_pending");
  }
  
  public static boolean isConfirming(Player player) {
    return player.hasMetadata("renaming_confirming");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */