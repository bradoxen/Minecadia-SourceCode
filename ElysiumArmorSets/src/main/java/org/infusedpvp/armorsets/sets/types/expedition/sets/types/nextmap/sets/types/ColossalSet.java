package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import com.massivecraft.factions.util.CC;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@ArmorCrystal(name = "Colossal", lore = {""}, outgoing = 3.75D, incoming = 2.5D, abilityChance = 0.35D)
public class ColossalSet extends ArmorSet {
  private final Map<UUID, Cooldown> cooldowns;
  
  public Map<UUID, Cooldown> getCooldowns() {
    return this.cooldowns;
  }
  
  public ColossalSet(DefaultConfig defaultConfig) {
    super("Colossal", "&a&lColossal", ChatColor.GREEN, new ItemBuilder(Material.SLIME_BLOCK), defaultConfig.getArmorOutgoing("colossal"), defaultConfig.getArmorIncoming("colossal"), 5.0D, 5.0D);
    this.cooldowns = new HashMap<>();
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.SWORD) {
      ItemBuilder itemBuilder = new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&a&lEffects:", "&f • Deal an extra 5% more damage to all enemies.", "&f • Enjoy a 5% damage reduction.", "");
      return addNBT(itemBuilder, getInternalName());
    } 
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(CC.translate(getPieceName(armorPiece))).lore("", "&7&oFrom the planet of Namek in the outskirts of our", "&7&osolar system, these monsters have been attacking our", "&7&ostars and stealing their power for their own. Leaving", "&7&ono trace of them once they've drained", "&7&oit down to their core.", "", "&a&lEffects:", "&f • Deal an extra 15% damage to all enemies.", "&f • Enjoy a 10% damage reduction.",
            "&f • Colossal Namekian's Shooter ability.", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &a&lMighty Helmet &8«";
      case CHESTPLATE:
        return "&8» &a&lShielding Chestplate &8«";
      case LEGGINGS:
        return "&8» &a&lReinforced Pants &8«";
      case BOOTS:
        return "&8» &a&lColossal Boots &8«";
      case SWORD:
        return "&8» &a&lSword of Namek &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(2.5D))
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&a&lColossal Shooter", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
      return;
    } 
    procAbility(armorHolder, attacked);
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(140, 180)));
  }
  
  public void procAbility(Player player, LivingEntity targ) {
    sendAbilityMessage(player, "&a&lColossal Shooter", "{0}", player.getName());
    final ArmorStand stand = player.getWorld().spawn(player.getLocation().clone().add(0.5D, 2.0D, 0.5D), ArmorStand.class);
    stand.setSmall(true);
    stand.setGravity(false);
    stand.setVisible(false);
    stand.setHelmet(new ItemStack(Material.SLIME_BLOCK));
    final Player target = (Player)targ;
    new BukkitRunnable() {
        private final double teleportDistance = 0.85D;
        
        public void run() {
          if (target.isDead() || !target.isOnline() || !target.isValid() || target.getWorld() != stand.getWorld()) {
            stand.remove();
            cancel();
            return;
          } 
          Location targetLocation = target.getEyeLocation();
          double distance = targetLocation.distance(stand.getLocation());
          if (distance > 15.0D) {
            stand.remove();
            cancel();
            return;
          } 
          if (distance <= 0.5D) {
            if (!LocUtil.canPvp(target, target.getLocation())) {
              stand.remove();
              cancel();
              return;
            } 
            stand.remove();
            target.damage(RandomUtil.getRandInt(25, 30));
            target.playSound(target.getLocation(), Sound.SLIME_ATTACK, 1.0F, 1.5F);
            cancel();
            return;
          } 
          Location standLocation = stand.getLocation();
          Vector direction = targetLocation.subtract(standLocation).toVector().normalize().multiply(0.85D);
          Location newLocation = standLocation.add(direction);
          stand.teleport(newLocation);
        }
      }.runTaskTimerAsynchronously(ArmorSetPlugin.getInstance(), 0L, 2L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */