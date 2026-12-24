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

@ArmorCrystal(name = "Antic", lore = {""}, incoming = 2.5D)
public class AnticSet extends ArmorSet {
  public AnticSet() {
    super("Antic", "&e&lAntic", ChatColor.YELLOW, new ItemBuilder(Material.GLASS), 0.0D, 0.0D, 0.0D, 0.0D);
    ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().add(this);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.BOW || armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.SWORD)
      return null; 
    ItemStack stack = addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore("", "&7&oSuch a prized item, yet so delicate, often viewed", "&7&oas fragile, but those who wear it know its might", "&7&oand the hold it has over them. Do not underestimate", "&7&othose who wear it, for it has power so ancient that", "&7&oone's plea cannot appease it.", "", "&e&lEffects:", "&f • Enjoy a 10% damage reduction from all enemies.", "",
            "&e&lEXPEDITION SET", "&7&oAll enchants below will have an increased", "&7&oproc chance of 1.25% per piece:", "&f ⭃ &6Armored", "&f ⭃ &3Abyss", "&f ⭃ &bReinforced", ""), getInternalName());
    NBTItem item = new NBTItem(stack);
    item.setBoolean("expeditionArmorSet", true);
    return item.getItem();
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &e&lAntic Helmet &8«";
      case CHESTPLATE:
        return "&8» &e&lAntic Chestplate &8«";
      case LEGGINGS:
        return "&8» &e&lAntic Leggings &8«";
      case BOOTS:
        return "&8» &e&lAntic Boots &8«";
    } 
    return super.getPieceName(armorPiece);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */