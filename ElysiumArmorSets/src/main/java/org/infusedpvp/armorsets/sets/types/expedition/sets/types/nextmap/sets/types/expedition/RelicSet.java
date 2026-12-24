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

@ArmorCrystal(name = "Relic", lore = {""}, outgoing = 1.25D)
public class RelicSet extends ArmorSet {
  public RelicSet() {
    super("Relic", "&7&lRelic", ChatColor.GRAY, new ItemBuilder(Material.OBSIDIAN), 0.0D, 0.0D, 0.0D, 0.0D);
    ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().add(this);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.BOW || armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.SWORD)
      return null; 
    ItemStack stack = addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore("", "&7&oWithin the deepest chasm under a pile", "&7&oof rocks, there lays a chest with the", "&7&opinnacle of armor, who wore this? And", "&7&owhy would they leave it here?", "", "&7&lEffects:", "&f • 25% Reward Boost for Island Creatures.", "&f • Deal an extra 5% damage to all enemies.", "",
            "&7&lEXPEDITION SET", "&7&oAll enchants below will have an increased", "&7&oproc chance of 1.25% per piece:", "&f ⭃ &6Lifesteal", "&f ⭃ &eAngelic", "&f ⭃ &eUnholy", ""), getInternalName());
    NBTItem item = new NBTItem(stack);
    item.setBoolean("expeditionArmorSet", true);
    return item.getItem();
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &7&lRelic Helmet &8«";
      case CHESTPLATE:
        return "&8» &7&lRelic Chestplate &8«";
      case LEGGINGS:
        return "&8» &7&lRelic Leggings &8«";
      case BOOTS:
        return "&8» &7&lRelic Boots &8«";
    } 
    return super.getPieceName(armorPiece);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */