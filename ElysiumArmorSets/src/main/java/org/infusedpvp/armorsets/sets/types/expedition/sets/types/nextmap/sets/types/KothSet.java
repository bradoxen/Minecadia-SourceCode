package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import com.massivecraft.factions.util.CC;
import com.rit.sucy.EnchantmentAPI;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;

@ArmorCrystal(name = "Koth", lore = {""}, outgoing = 5.0D, incoming = 0.0D)
public class KothSet extends ArmorSet {
  public KothSet(DefaultConfig defaultConfig) {
    super("Koth", "&f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l", ChatColor.WHITE, new ItemBuilder(Material.REDSTONE_TORCH_ON), defaultConfig.getArmorOutgoing("koth"), defaultConfig.getArmorIncoming("koth"), 10.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.SWORD) {
      ItemBuilder builder = new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&f&lEffects:", "&f • Deal 15% more damage to enemies.", "&f • Deal 20% more damage to mobs.", "");
      if (armorPiece != ArmorPiece.SWORD) {
        EnchantmentAPI.getEnchantment("Lifesteal").addToItem(builder, 5);
        EnchantmentAPI.getEnchantment("Silence").addToItem(builder, 4);
      } 
      return addNBT(builder, getInternalName());
    } 
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 5).enchantment(Enchantment.DURABILITY, 3).name(CC.translate(getPieceName(armorPiece))).lore(" ", "&7&oAn armorset rewarded to only those", "&7&owho known throughout the pirate realm", "&7&oas Kings!", "", "&f&lEffects:", "&f • 50% chance to negate damage from mobs.", "&f • Permanent Speed III", "&f • Receives 10% less damage from players & mobs.", "",
            "&f&lAbility:", "&fWhile wearing this set, you are able", "&fto capture outposts much faster!", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Cap of the Hill &8«";
      case CHESTPLATE:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Shield of the Hill &8«";
      case LEGGINGS:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Trousers of the Hill &8«";
      case BOOTS:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Shoes of the Hill &8«";
      case SWORD:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Poker &8«";
      case AXE:
        return "&8» &f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l Stabber &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
  }
  
  public void onUnEquip(Player player) {
    player.removePotionEffect(PotionEffectType.SPEED);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */