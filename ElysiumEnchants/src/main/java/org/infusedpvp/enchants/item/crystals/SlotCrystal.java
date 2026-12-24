package org.infusedpvp.enchants.item.crystals;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class SlotCrystal extends ApplicableItem {
  private final Material BOOK_MATERIAL;
  
  private final String ITEM_NAME;
  
  private final ChatColor LORE_COLOR;
  
  public SlotCrystal() {
    super("Slot");
    this.BOOK_MATERIAL = Material.DIAMOND;
    this.ITEM_NAME = StringUtil.color("&8» &6&lSlot Crystal &8«");
    this.LORE_COLOR = ChatColor.GOLD;
  }
  
  public static SlotCrystal get() {
    return ItemManager.slotCrystal();
  }
  
  public int getSlots(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasLore())
      return -1; 
    for (int i = itemMeta.getLore().size() - 1; i >= 0; i--) {
      String line = itemMeta.getLore().get(i);
      if (line.startsWith(this.LORE_COLOR.toString()) && (line.endsWith(" slot") || line.endsWith(" slots")))
        return StringUtil.tryParseInt(ChatColor.stripColor(line.split(" ")[0])); 
    } 
    return -1;
  }
  
  public void setSlots(ItemStack itemStack, int slots) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    boolean foundSlots = false;
    List<String> newLore = new ArrayList<>();
    for (String line : lore) {
      if (line.startsWith(this.LORE_COLOR.toString()) && (line.endsWith(" slot") || line.endsWith(" slots"))) {
        foundSlots = true;
        newLore.add(StringUtil.format("{0}{1} slot{2}", this.LORE_COLOR, slots, (slots == 1) ? "" : "s"));
        continue;
      } 
      newLore.add(line);
    } 
    if (!foundSlots)
      newLore.add(StringUtil.format("{0}{1} slot{2}", this.LORE_COLOR, slots, (slots == 1) ? "" : "s"));
    itemMeta.setLore(newLore);
    itemStack.setItemMeta(itemMeta);
  }
  
  public void incrementSlots(ItemStack itemStack) {
    setSlots(itemStack, getSlots(itemStack) + 1);
  }
  
  public void decrementSlots(ItemStack itemStack) {
    setSlots(itemStack, getSlots(itemStack) - 1);
  }
  
  public void giveSlots(ItemStack itemStack) {
    if (hasSlots(itemStack))
      return; 
    int slots = RandomUtil.getRandInt(2, RandomUtil.getRandInt(4, 6));
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    lore.add(StringUtil.format("{0}{1} slot{2}", this.LORE_COLOR, slots, (slots == 1) ? "" : "s"));
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
  }
  
  public boolean hasSlots(ItemStack itemStack) {
    return (MaterialList.EVERYTHING.hasMaterial(itemStack.getType()) && getSlots(itemStack) >= 0);
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(this.BOOK_MATERIAL).name(this.ITEM_NAME).lore("", "&fAdds +1 enchantment slot to", "&fany piece of equipment. ", "", "&7&oPlace this on an item to apply it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(this.ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).endsWith("Adds +1 enchantment slot to")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (!MaterialUtil.isEquipment(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou can only place a &6&lSlot Crystal &con equipment."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    incrementSlots(itemStack);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */