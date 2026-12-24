package org.infusedpvp.bins.struct;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public enum CollectionType {
  GIFT("&B&lGifts Claim", Material.DIAMOND, Arrays.asList("&7&oYou might be a popular guy if you", "&7&ohave some items in here!")),
  EXPEDITION("&6&lExpedition Claim", Material.BOAT, Arrays.asList("&7&oIt seems like you may be a slave", "&7&oto the expeditions if this is full!")),
  EXPEDITION_ARMOR("&6&lExpedition Armor Claim", Material.DIAMOND_CHESTPLATE, Arrays.asList("&7&oIt seems like you may be a slave", "&7&oto the expeditions if this is full!")),
  EXPEDITION_MISC("&6&lExpedition Claim", Material.DIAMOND, Arrays.asList("&7&oIt seems like you may be a slave", "&7&oto the expeditions if this is full!")),
  EXPEDITION_PETS("&6&lExpedition Claim", Material.MONSTER_EGG, Arrays.asList("&7&oIt seems like you may be a slave", "&7&oto the expeditions if this is full!")),
  EXPEDITION_RUNES("&6&lExpedition Claim", Material.EMERALD, Arrays.asList("&7&oIt seems like you may be a slave", "&7&oto the expeditions if this is full!")),
  MISCELLANEOUS("&3&lMisc Claim", Material.CHEST, Arrays.asList("&7&oOh well, it seems i have some miscellaneous", "&7&oitems, who knows if they are any good!")),
  UNKNOWN("&8???", Material.BEDROCK, Collections.singletonList("Idk Poop"));
  
  private final String displayName;
  
  private final Material material;
  
  private final List<String> lore;
  
  CollectionType(String displayName, Material material, List<String> lore) {
    this.displayName = displayName;
    this.material = material;
    this.lore = lore;
  }
  
  public String getInternalName() {
    return name();
  }
  
  public String getColor() {
    return this.displayName.substring(0, 2);
  }
  
  public ItemStack build() {
    ItemBuilder builder = new ItemBuilder(this.material).name("&8» " + getDisplayName() + " &8«");
    builder.lore(this.lore);
    builder.lore("", "&fShift Click me to clear this collection bin!", "&fClick me to access this collection bin", "&fand collect your lost treasures!", "");
    return builder;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public Material getMaterial() {
    return this.material;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */