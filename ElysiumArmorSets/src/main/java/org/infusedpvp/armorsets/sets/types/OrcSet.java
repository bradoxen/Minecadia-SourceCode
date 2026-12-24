package org.infusedpvp.armorsets.sets.types;

import com.massivecraft.factions.util.CC;
import com.rit.sucy.EnchantmentAPI;
import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;

@ArmorCrystal(name = "Orc", lore = {""}, outgoing = 2.5D, incoming = 2.5D)
public class OrcSet extends ArmorSet {
  public OrcSet(DefaultConfig defaultConfig) {
    super("Orc", "&b&lOrc", ChatColor.AQUA, new ItemBuilder(Material.EMERALD), defaultConfig.getArmorOutgoing("orc"), defaultConfig.getArmorIncoming("orc"), 5.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.SWORD || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.AXE) {
      ItemBuilder builder = new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&b&lEffects:", "&f • Deal 10% more durability damage.", "&f • Deal 5% more damage to players holding axes.", "");
      EnchantmentAPI.getEnchantment("Lifesteal").addToItem(builder, 5);
      EnchantmentAPI.getEnchantment("Silence").addToItem(builder, 4);
      return addNBT(builder, getInternalName());
    } 
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(CC.translate(getPieceName(armorPiece))).lore(" ", "&7&oBecome enraged like a beast while wearing", "&7&othis set for those who play both passive", "&7&odealers!", "", "&b&lEffects:", "&f • Deal an extra 10% damage to all enemies.", "&f • Enjoy a 10% damage reduction.", "", "&b&lAbility:",
            "&fWhile wearing this set, you can become", "&fEnraged and recieve a great amount of", "&fstrength for a limited time", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &b&lOrc Headgear &8«";
      case CHESTPLATE:
        return "&8» &b&lOrc Thornplate &8«";
      case LEGGINGS:
        return "&8» &b&lOrc Kneeguard &8«";
      case BOOTS:
        return "&8» &b&lOrc Fuzzy Boots &8«";
      case AXE:
        return "&8» &b&lOrc Axe &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onDamaged(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(5.0D))
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&b&lOrc Enrage", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(60, 80)));
      return;
    } 
    sendAbilityMessage(armorHolder, "&b&lOrc Enrage", "{0}", armorHolder.getName());
    EffectUtil.applyEffect(armorHolder, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 120, 2));
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(60, 80)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */