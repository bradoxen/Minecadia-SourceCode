package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;

import java.util.Optional;

@ArmorCrystal(name = "Leviathan", lore = {""}, outgoing = 5.0D, incoming = 1.25D)
public class LeviathanSet extends ArmorSet {
  public LeviathanSet(DefaultConfig defaultConfig) {
    super("Leviathan", "&3&lLeviathan", ChatColor.DARK_AQUA, new ItemBuilder(Material.INK_SACK).durability(DyeColor.CYAN.getDyeData()), defaultConfig.getArmorOutgoing("leviathan"), defaultConfig.getArmorIncoming("leviathan"), 10.0D, 5.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.SWORD || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.AXE) {
      ItemBuilder builder = new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&3&lEffects:", "&f • Deal 10% more damage in water.", "&f • Deal 5% more damage to players holding swords.", "");
      EnchantmentAPI.getEnchantment("Lifesteal").addToItem(builder, 5);
      EnchantmentAPI.getEnchantment("Silence").addToItem(builder, 4);
      return addNBT(builder, getInternalName());
    } 
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore(" ", "&7&oAn armorset that is used to", "&7&oconquer and win battles all", "&7&othroughout the ocean!", "", "&3&lEffects:", "&f • +4 Max Hearts.", "&f • Deal an extra 15% damage.", "&f • Enjoy a 5% damage reduction.", "",
            "&3&lAbility:", "&f5% to dodge Incoming Hits", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &3&lWater Proof Goggles &8«";
      case CHESTPLATE:
        return "&8» &3&lSoaked Vest &8«";
      case LEGGINGS:
        return "&8» &3&lEmpowered Legs of Water &8«";
      case BOOTS:
        return "&8» &3&lWater Dripped Shoes &8«";
      case AXE:
        return "&8» &3&lAqua Axe &8«";
    } 
    return getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    double bonusHealth = 0.0D;
    boolean santa = player.hasMetadata("santaMask");
    boolean vandalCrew = player.hasMetadata("vandalCrew");
    boolean lovers = player.hasMetadata("loversBalloon");
    if (santa)
      bonusHealth += 4.0D; 
    if (vandalCrew)
      bonusHealth += 4.0D; 
    if (lovers)
      bonusHealth += 4.0D; 
    player.setMaxHealth(20.0D + bonusHealth + 8.0D);
    player.setMetadata("levi", new FixedMetadataValue(ArmorSetPlugin.getInstance(), true));
  }
  
  public void onUnEquip(Player player) {
    player.setMaxHealth(20.0D);
    player.removeMetadata("levi", ArmorSetPlugin.getInstance());
  }
  
  public void onAttackWithWeapon(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (attacked instanceof Player) {
      Player player = (Player)attacked;
      if (armorHolder.getLocation().getBlock().getType().equals(Material.WATER) || armorHolder.getLocation().getBlock().getType().equals(Material.STATIONARY_WATER))
        event.setDamage(event.getDamage() + event.getDamage() * 0.1D); 
      if (player.getItemInHand() != null && player.getItemInHand().getType().name().endsWith("_SWORD"))
        event.setDamage(event.getDamage() + event.getDamage() * 0.05D); 
    } 
  }
  
  public void onDamaged(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(0.5D))
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&3&lLeviathan Dodge", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      return;
    } 
    sendAbilityMessage(armorHolder, "&3&lLeviathan Dodge", "{0}", armorHolder.getName());
    event.setDamage(0.0D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */