package org.infusedpvp.enchants.item.scroll;

import com.infusedpvp.commons.nbt.NBTItem;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staritems.StarItemFeature;

public class StarExtractorScroll {
  private final StarItemFeature starFeature = FeatureManager.getInstance().getByClass(StarItemFeature.class);
  
  public static ItemStack createItem() {
    ItemBuilder builder = new ItemBuilder(Material.SHEARS);
    builder.name("&8» &c&lS&6&LT&E&LA&A&LR &f&lExtractor&7 &8«");
    builder.lore("&7This scroll will extract any kind of star item");
    builder.lore("&7That is applied on any item.");
    builder.lore("");
    builder.lore("&dDrag 'n Drop on any armor piece to extract.");
    builder.glow();
    NBTItem item = new NBTItem(builder);
    item.setString("starExtract", "01");
    return item.getItem();
  }
  
  public boolean isItem(ItemStack cursor) {
    if (cursor == null || cursor.getType().equals(Material.AIR))
      return false; 
    return new NBTItem(cursor).hasKey("starExtract");
  }
  
  public boolean canApply(ItemStack item, ItemStack cursor) {
    return (isItem(cursor) && hasStarItem(item));
  }
  
  public boolean hasStarItem(ItemStack is) {
    if (is == null || is.getType().equals(Material.AIR))
      return false; 
    return new NBTItem(is).hasKey("starType");
  }
  
  public ItemStack removeStarItem(ItemStack item) {
    if (!hasStarItem(item))
      return null; 
    ItemBuilder builder = new ItemBuilder(item);
    ItemStack replaced = removeLoreLine(builder, "STAR ITEM");
    NBTItem nbtItem = new NBTItem(replaced);
    nbtItem.removeKey("starType");
    return nbtItem.getItem();
  }
  
  private static ItemStack removeLoreLine(ItemStack item, String target) {
    ItemMeta meta = item.getItemMeta();
    if (meta != null && meta.hasLore()) {
      List<String> lore = meta.getLore().stream()
        .filter(line -> !line.contains(target))
        .collect(Collectors.toList());
      meta.setLore(lore);
      item.setItemMeta(meta);
    } 
    return item;
  }
  
  public StarItemFeature getStarFeature() {
    return this.starFeature;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */