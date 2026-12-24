package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types.expedition;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

@ArmorCrystal(name = "Serpent", lore = {""}, outgoing = 3.75D)
public class SerpentSet extends ArmorSet {
  public SerpentSet() {
    super("Serpent", "&a&lSerpent", ChatColor.GREEN, new ItemBuilder(Material.SLIME_BALL), 7.5D, 0.0D, 0.0D, 0.0D);
    ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().add(this);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.BOW || armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.SWORD)
      return null; 
    ItemStack stack = addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore("", "&7&oSlither in, slither out, It's what a", "&7&oserpent knows best. For one to truly", "&7&obe a serpent, one must infiltrate", "&7&othe enemies nest.", "", "&a&lEffects:", "&f • Deal an extra 15% damage to all enemies.", "", "&a&lEXPEDITION SET",
            "&7&oAll enchants below will have an increased", "&7&oproc chance of 1.25% per piece:", "&f ⭃ &6Crushing", "&f ⭃ &6Trickshot", "&f ⭃ &bFrozen", ""), getInternalName());
    NBTItem item = new NBTItem(stack);
    item.setBoolean("expeditionArmorSet", true);
    return item.getItem();
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &a&lSerpent Helmet &8«";
      case CHESTPLATE:
        return "&8» &a&lSerpent Chestplate &8«";
      case LEGGINGS:
        return "&8» &a&lSerpent Leggings &8«";
      case BOOTS:
        return "&8» &a&lSerpent Boots &8«";
    } 
    return super.getPieceName(armorPiece);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */