package org.infusedpvp.expeditions.struct.item;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;

public class ExpeditionItems {
  public static ItemStack buildExpeditionStar() {
    ItemBuilder builder = new ItemBuilder(Material.NETHER_STAR);
    builder.name("&6&lExpedition &f&lStar");
    builder.lore("");
    builder.lore("&fThis star allows you to craft a");
    builder.lore("&fpiece of Expedition Armor.");
    builder.lore("");
    builder.lore("&7&oPlace this on a piece of regular");
    builder.lore("&7&odiamond armor to craft Expedition Armor.");
    NBTItem item = new NBTItem(builder);
    item.setString("expeditionItem", "expeditionStar");
    return item.getItem();
  }
  
  public static ItemStack buildExpeditionArmor(ArmorPiece piece) {
    if (piece == ArmorPiece.BOW)
      return null; 
    if (piece == ArmorPiece.AXE || piece == ArmorPiece.SWORD) {
      ItemBuilder itemBuilder = new ItemBuilder(piece.getDefaultMaterial()).name("&6&lExpedition &f&lWeapon").enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).lore("", "&7&oWeapons crafted with the purest of stars.", "", "&7&oCan only be used in Expeditions.", "");
      NBTItem nBTItem = new NBTItem(itemBuilder);
      nBTItem.setBoolean("expeditionArmor", true);
      return nBTItem.getItem();
    } 
    ItemBuilder builder = new ItemBuilder(piece.getDefaultMaterial()).name("&6&lExpedition &f&lArmor").enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).lore("", "&7&oArmor crafted with the purest of stars.", "", "&7&oCan only be used in Expeditions.", "");
    NBTItem item = new NBTItem(builder);
    item.setBoolean("expeditionArmor", true);
    return item.getItem();
  }
  
  public void setup() {
    ClickItemFeature feature = FeatureManager.getInstance().getByClass(ClickItemFeature.class);
    feature.registerItem(new LevelSkipItem());
    feature.registerItem(new MaxLevelSkipItem());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */