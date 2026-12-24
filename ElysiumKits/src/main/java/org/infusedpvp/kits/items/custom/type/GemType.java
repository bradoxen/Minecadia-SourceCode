package org.infusedpvp.kits.items.custom.type;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.kits.struct.KitData;

public enum GemType {
  VKIT("VKIT", "%type% &7Shard", Arrays.asList("", "&7Right click on me to redeem access to", "&7the %type%&7 kit.", ""), Material.PRISMARINE_SHARD),
  GKIT("GKIT", "%type% &7Gem", Arrays.asList("", "&7Right click on me to redeem access to", "&7the %type%&7 kit.", ""), Material.DIAMOND);
  
  private final String internalName;
  
  private final String displayName;
  
  private final List<String> lore;
  
  private final Material material;
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public List<String> getLore() {
    return this.lore;
  }
  
  public Material getMaterial() {
    return this.material;
  }
  
  GemType(String internalName, String displayName, List<String> lore, Material material) {
    this.internalName = internalName;
    this.displayName = displayName;
    this.lore = lore;
    this.material = material;
  }
  
  public static ItemStack build(GemType gemType, KitData kitData) {
    ItemBuilder itemBuilder = new ItemBuilder(gemType.getMaterial());
    itemBuilder.name(gemType.getDisplayName().replace("%type%", kitData.getDisplayName()));
    List<String> lore = gemType.getLore().stream()
      .map(line -> line.replace("%type%", kitData.getDisplayName()))
      .collect(Collectors.toList());
    itemBuilder.lore(lore);
    NBTItem nbtItem = new NBTItem(itemBuilder);
    nbtItem.setString("kitType", kitData.getInternalName());
    nbtItem.setString("gemType", gemType.getInternalName());
    nbtItem.setBoolean("isGem", true);
    return nbtItem.getItem();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */