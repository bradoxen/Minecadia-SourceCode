package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.armorsets.struct.task.AmethystMelodyRotTask;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;

import java.util.Optional;

@ArmorCrystal
public class NovaSet extends ArmorSet {
  public NovaSet(DefaultConfig defaultConfig) {
    super("Nova", "&d&lNova", ChatColor.LIGHT_PURPLE, new ItemStack(Material.DOUBLE_PLANT, 1, (short)5), defaultConfig.getArmorOutgoing("nova"), defaultConfig.getArmorIncoming("nova"), 5.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.SWORD)
      return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&d&lEffects:", "&f • Deal an extra 5% damage to all enemies.", ""), getInternalName());
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&7&oThis legendary armor set is the pinnacle of", "&7&oprotection, revered for its unmatched power", "&7&oand resilience, commanding respect and fear", "&7&oacross the cosmos.", "", "&d&lEffects:", "&f • Deal an extra 25% more damage to all enemies.", "&f • Enjoy a 20% damage reduction from all enemies.", "&f • Permanent Speed IV effect.",
            "&f • Galaxy Rot ability.", "", "&d&lAbility:", "&fGalaxy Rot ability &7&o(Rot the planet below by summon some purple goo)", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &d&lNova Cap &8«";
      case CHESTPLATE:
        return "&8» &d&lNova Vest &8«";
      case LEGGINGS:
        return "&8» &d&lNova Greaves &8«";
      case BOOTS:
        return "&8» &d&lNova Footwraps &8«";
      case SWORD:
        return "&8» &d&lNova Knife &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3), true);
  }
  
  public void onUnEquip(Player player) {
    player.removePotionEffect(PotionEffectType.SPEED);
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(15.0D))
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&d&lGalaxy Rot", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
      return;
    } 
    sendAbilityMessage(armorHolder, "&d&lGalaxy Rot", "&7{0}", armorHolder.getName());
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
    new AmethystMelodyRotTask(armorHolder).runTaskTimer(ArmorSetPlugin.getInstance(), 0L, 2L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */