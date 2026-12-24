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
import org.bukkit.metadata.FixedMetadataValue;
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

import java.util.Optional;

@ArmorCrystal(name = "Rover", lore = {""}, outgoing = 0.0D, incoming = 5.0D)
public class RoverSet extends ArmorSet {
  public RoverSet(DefaultConfig defaultConfig) {
    super("Rover", "&f&lRover", ChatColor.WHITE, new ItemBuilder(Material.QUARTZ), defaultConfig.getArmorOutgoing("rover"), defaultConfig.getArmorIncoming("rover"), 10.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.SWORD)
      return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&f&lEffects:", "&f • Deal 10% more damage towards enemies.", "&f • 100% chance to block Phoenix", ""), getInternalName());
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(CC.translate(getPieceName(armorPiece))).lore(" ", "&7&oAn armorset for those who prefer", "&7&oto play passively while making you", "&7&olook confident.", "", "&f&lEffects:", "&f • Enjoy a 20% damage reduction from enemies.", "&f • Walk around with confidence.", "&f • Spiritual Damage ability.", "",
            "&f&lAbility:", "&fSpiritual Damage ability &7&o(Summons a heat seeking lantern)", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &f&lRover Helmet &8«";
      case CHESTPLATE:
        return "&8» &f&lRover Chestplate &8«";
      case LEGGINGS:
        return "&8» &f&lRover Leggings &8«";
      case BOOTS:
        return "&8» &f&lRover Boots &8«";
      case SWORD:
        return "&8» &f&lRover Blade &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.setMetadata("rover_set", new FixedMetadataValue(ArmorSetPlugin.getInstance(), true));
  }
  
  public void onUnEquip(Player player) {
    player.removeMetadata("rover_set", ArmorSetPlugin.getInstance());
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(5.0D))
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&f&lSpiritual Damager", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 160)));
      return;
    } 
    procAbility(armorHolder, attacked);
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 160)));
  }
  
  public void procAbility(Player player, LivingEntity targ) {
    sendAbilityMessage(player, "&f&lSpiritual Damager", "{0}", player.getName());
    final ArmorStand stand = player.getWorld().spawn(player.getLocation().clone().add(0.5D, 2.0D, 0.5D), ArmorStand.class);
    stand.setSmall(true);
    stand.setGravity(false);
    stand.setVisible(false);
    stand.setHelmet(new ItemStack(Material.SEA_LANTERN));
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
          if (distance > 25.0D) {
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
            target.playSound(target.getLocation(), Sound.ANVIL_BREAK, 1.0F, 1.5F);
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