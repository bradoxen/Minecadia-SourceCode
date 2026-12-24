package org.infusedpvp.enchants.item;

import com.infusedpvp.commons.nbt.NBTItem;
import org.bukkit.EntityEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.event.ApplicableItemApplyEvent;

public abstract class ApplicableItem {
  private final String name;
  
  public ApplicableItem(String name) {
    this.name = name;
  }
  
  public abstract ItemStack createItem();
  
  public abstract boolean isItem(ItemStack paramItemStack);
  
  public abstract boolean canApply(Player paramPlayer, ItemStack paramItemStack1, ItemStack paramItemStack2);
  
  public abstract boolean tryToApply(Player paramPlayer, ItemStack paramItemStack1, ItemStack paramItemStack2);
  
  public void removeFromItem(ItemStack itemStack) {}
  
  public boolean overridesApplication() {
    return false;
  }
  
  public void applyToItem(Player player, ItemStack itemStack, ItemStack cursor, InventoryClickEvent event) {
    event.setCancelled(true);
    if (tryToApply(player, itemStack, cursor)) {
      ApplicableItemApplyEvent applyEvent = new ApplicableItemApplyEvent(player, this, cursor, itemStack);
      applyEvent.call();
      if (cursor.getAmount() > 1) {
        cursor.setAmount(cursor.getAmount() - 1);
        player.setItemOnCursor(cursor);
      } else {
        player.setItemOnCursor(null);
      } 
      player.updateInventory();
      playSound(player, true);
    } else {
      playSound(player, false);
    } 
  }
  
  public void playSound(Player player, boolean success) {
    if (success) {
      player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
      player.playEffect(EntityEffect.VILLAGER_HAPPY);
    } else {
      player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
      player.playEffect(EntityEffect.VILLAGER_ANGRY);
    } 
  }
  
  public ItemStack getItem() {
    NBTItem item = new NBTItem(createItem());
    item.setString("applicableItem", this.name);
    return item.getItem();
  }
  
  public String getName() {
    return this.name;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */