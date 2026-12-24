package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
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
import org.infusedpvp.armorsets.struct.task.SnowifyAbilityTask;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;

import java.util.Optional;

@ArmorCrystal
public class BlizzardSet extends ArmorSet {
  public BlizzardSet(DefaultConfig defaultConfig) {
    super("Blizzard", "&3&lBlizzard", ChatColor.DARK_AQUA, new ItemStack(Material.SNOW_BALL, 1), defaultConfig.getArmorOutgoing("blizzard"), defaultConfig.getArmorIncoming("blizzard"), 0.0D, 5.0D);
  }

  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
      return null;
    if (armorPiece == ArmorPiece.SWORD)
      return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&3&lEffects:", "&f • Enjoy a 5% damage reduction from all enemies.", ""), getInternalName());
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&7&oForged in the heart of a relentless blizzard,", "&7&othis armor is bestowed upon those who", "&7&ocan command the fury of the frozen tempest.", "&7&oA symbol of unrivaled resilience and power.", "", "&3&lEffects:", " &f• Deal an extra 25% damage to all enemies.", " &f• Enjoy a 20% damage reduction from all enemies.", " &f• Permanent Speed IV effect.",
            " &f• Snowify ability.", "", "&3&lAbility:", "&fSnowify ability &7&o(Shoot waves of snowballs out your body to harm enemies)", ""), getInternalName());
  }

  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &3&lFrost Crown &8«";
      case CHESTPLATE:
        return "&8» &3&lBlizzard Chestguard &8«";
      case LEGGINGS:
        return "&8» &3&lGlacial Leggings &8«";
      case BOOTS:
        return "&8» &3&lSnowy Boots &8«";
      case SWORD:
        return "&8» &3&lGlacial Edge &8«";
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
      sendAbilityMessage(armorHolder, "&3&lSnowify", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
      return;
    }
    sendAbilityMessage(armorHolder, "&3&lSnowify", "&7{0}", armorHolder.getName());
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
    new SnowifyAbilityTask(armorHolder, 5).runTaskTimer(ArmorSetPlugin.getInstance(), 0L, 20L);
  }

  @EventHandler
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    Entity damager = event.getDamager();
    Entity entity = event.getEntity();
    if (damager instanceof org.bukkit.entity.Snowball && damager.hasMetadata("blizzardSnowballs")) {
      Player summoner = Bukkit.getPlayer(damager.getMetadata("blizzardSnowballs").get(0).asString());
      if (entity instanceof Player &&
              summoner != null) {
        if (((Player)entity).getPlayer() == summoner)
          return;
        if (FactionUtil.isAlly(((Player)entity).getPlayer(), summoner))
          return;
        Player hitPlayer = (Player)entity;
        hitPlayer.damage(18.0D);
        hitPlayer.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 100, 3));
      }
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */