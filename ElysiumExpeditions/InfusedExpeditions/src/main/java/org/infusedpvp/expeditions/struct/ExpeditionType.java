package org.infusedpvp.expeditions.struct;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

public enum ExpeditionType {
  UNCHARTED_ISLES("Uncharted_Isles", "&a&lUncharted Isles", new ItemStack(Material.IRON_FENCE), "This vast series of islands that hold an insurmountable amount of treasure, was thought to be lost to ancient history, but it has resurfaced. Only this time the treasure is under the protection of mythical creatures. Do you have what it takes to earn some of the best treasure out there?");
  
  private Location hub;
  
  private final String lore;
  
  private final ItemStack displayStack;
  
  private final String displayName;
  
  private final String name;
  
  public String getName() {
    return this.name;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public ItemStack getDisplayStack() {
    return this.displayStack;
  }
  
  public String getLore() {
    return this.lore;
  }
  
  public Location getHub() {
    return this.hub;
  }
  
  ExpeditionType(String internal, String displayName, ItemStack displayStack, String lore) {
    this.name = internal;
    this.displayName = displayName;
    this.displayStack = displayStack;
    this.lore = lore;
  }
  
  public ItemStack buildDisplayStack() {
    ItemBuilder builder = new ItemBuilder(this.displayStack);
    builder.name(this.displayName);
    builder.lore("");
    for (String s : StringUtil.formatLore(this.lore))
      builder.lore(s); 
    builder.lore("");
    builder.lore("&f&o&nLeft click&7&o this glass pane to");
    builder.lore("&7&oshow the various worlds that");
    builder.lore("&7&oyou can connect to.");
    builder.lore("");
    builder.lore("&f&o&nRight click&7&o this glass pane to");
    builder.lore("&7&oshow their various island tiers and");
    builder.lore("&7&otheir respective mobs and rewards.");
    builder.lore("");
    return builder;
  }
  
  public void setHub(Location hub) {
    this.hub = hub;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */