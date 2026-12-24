package org.infusedpvp.enchants.item.shard;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.util.material.MaterialList;

public class DepthStriderShard extends ApplicableItem {
  private final Material BOOK_MATERIAL;
  
  private final String ITEM_NAME;
  
  public DepthStriderShard() {
    super("DepthShard");
    this.BOOK_MATERIAL = Material.PRISMARINE_SHARD;
    this.ITEM_NAME = StringUtil.color("&8» &5&lDepth Strider Shard &8«");
  }
  
  public static DepthStriderShard get() {
    return ItemManager.depthShard();
  }
  
  public ItemStack createItem() {
    ItemBuilder itemBuilder = new ItemBuilder(this.BOOK_MATERIAL).name(this.ITEM_NAME).lore("", "&fApplies &f&nDepth Strider&f to any", "&fpair of boots.", " ", "&7&oPlace this on boots to apply it.", "");
    ItemMeta meta = itemBuilder.getItemMeta();
    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
    itemBuilder.setItemMeta(meta);
    return itemBuilder;
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(this.ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(2).equals("pair of boots.")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (!MaterialList.BOOTS.hasMaterial(itemStack.getType())) {
      player.sendMessage(Enchants.prefix("&cThis item can only be applied to boots."));
      return false;
    } 
    if (itemStack.containsEnchantment(Enchantment.DEPTH_STRIDER)) {
      player.sendMessage(Enchants.prefix("&cThis item already has Depth Strider applied to it."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    itemMeta.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
    itemStack.setItemMeta(itemMeta);
    StatTrackerScroll.get().invalidate(itemStack);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */