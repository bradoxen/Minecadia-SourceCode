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

@ArmorCrystal(name = "Mermaid", lore = {""}, incoming = 1.25D, outgoing = 1.25D)
public class MermaidSet extends ArmorSet {
  public MermaidSet() {
    super("Mermaid", "&3&lMermaid", ChatColor.DARK_AQUA, new ItemBuilder(Material.WATER_BUCKET), 0.0D, 5.0D, 0.0D, 0.0D);
    ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().add(this);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.BOW || armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.SWORD)
      return null; 
    ItemStack stack = addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore("", "&7&oArmor once thought to belong to a graceful race", "&7&oof creatures who rules below the sea. It was believed", "&7&othey were hunted to extinction by those who sailed", "&7&othe sea and left no trace behind. Except now...", "", "&3&lEffects:", "&f • 5% Reward Boost for Island Creatures.", "&f • Deal 20% extra damage to Island #4 creatures.", "&f • 5% Deal an extra 5% damage to all enemies.",
            "&f • Enjoy a 5% damage reduction from all enemies.", "", "&3&lEXPEDITION SET", "&7&oAll enchants below will have an increased", "&7&oproc chance of 1.25% per piece:", "&f ⭃ &6Enlighted", "&f ⭃ &eTank", "&f ⭃ &bImplants", ""), getInternalName());
    NBTItem item = new NBTItem(stack);
    item.setBoolean("expeditionArmorSet", true);
    return item.getItem();
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &3&lMermaid Helmet &8«";
      case CHESTPLATE:
        return "&8» &3&lMermaid Chestplate &8«";
      case LEGGINGS:
        return "&8» &3&lMermaid Leggings &8«";
      case BOOTS:
        return "&8» &3&lMermaid Boots &8«";
    } 
    return super.getPieceName(armorPiece);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */