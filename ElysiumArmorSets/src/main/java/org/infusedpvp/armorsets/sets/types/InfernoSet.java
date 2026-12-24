package org.infusedpvp.armorsets.sets.types;

import com.rit.sucy.EnchantmentAPI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.EntityUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;

@ArmorCrystal(name = "Inferno", lore = {""}, outgoing = 5.0D, incoming = 0.0D, abilityChance = 0.35D)
public class InfernoSet extends ArmorSet {
  public static List<Location> getWebs() {
    return webs;
  }
  
  private static final List<Location> webs = new ArrayList<>();

  private final Map<UUID, Cooldown> heatwaveCd;

  public Map<UUID, Cooldown> getHeatwaveCd() {
    return this.heatwaveCd;
  }
  
  public InfernoSet(DefaultConfig defaultConfig) {
    super("Inferno", "&6&lInferno", ChatColor.GOLD, new ItemBuilder(Material.BLAZE_ROD), defaultConfig.getArmorOutgoing("inferno"), defaultConfig.getArmorIncoming("inferno"), 5.0D, 5.0D);
    this.heatwaveCd = new HashMap<>();
  }
  
  public static List<Vector> getHollowCube(Location corner1, Location corner2) {
    List<Vector> result = new ArrayList<>();
    int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
    int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
    int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
    int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
    int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
    int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());
    for (int i = minX; i <= maxX; i++) {
      for (int j = minZ; j <= maxZ; j++) {
        result.add(new Vector(i, minY, j));
        result.add(new Vector(i, maxY, j));
      } 
    } 
    for (int x = minX; x <= maxX; x++) {
      for (int y = minY; y <= maxY; y++) {
        result.add(new Vector(x, y, minZ));
        result.add(new Vector(x, y, maxZ));
      } 
    } 
    for (int z = minZ; z <= maxZ; z++) {
      for (int y = minY; y <= maxY; y++) {
        result.add(new Vector(minX, y, z));
        result.add(new Vector(maxX, y, z));
      } 
    } 
    return result;
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.SWORD || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.AXE) {
      ItemBuilder builder = new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&6&lEffects:", "&f • Enjoy a 5% damage reduction from enemies.", "&f • Deal an extra 5% damage to all enemies.", "");
      EnchantmentAPI.getEnchantment("Lifesteal").addToItem(builder, 5);
      EnchantmentAPI.getEnchantment("Silence").addToItem(builder, 4);
      return addNBT(builder, getInternalName());
    } 
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore(" ", "&7&oOne of the most sacred pieces of armor", "&7&ohanded down to those who are worthy", "&7&oof yielding the power of the sun!", "", "&6&lEffects:", "&f • Permanent Fire Resistance I effect.", "&f • Deal an extra 20% damage to all enemies.", "&f • Amaterasu ability.", "&f • Heatwave ability.",
            "", "&6&lAbilities:", "&fAmaterasu ability &7&o(Summons cob webs and bleed effect)", "&fHeatwave ability &7&o(Pushes back opponents and damages them)", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &6&lCap of Ignition &8«";
      case CHESTPLATE:
        return "&8» &6&lVest of Combustion &8«";
      case LEGGINGS:
        return "&8» &6&lScorched Leggings &8«";
      case BOOTS:
        return "&8» &6&lPyromaniac Boots &8«";
      case AXE:
        return "&8» &6&lSuper Hot Fire &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0), true);
  }
  
  public void onUnEquip(Player player) {
    player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(5.0D))
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("flameCloakStarItem")).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&6&lInferno Amaterasu", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 140)));
      return;
    } 
    sendAbilityMessage(armorHolder, "&6&lInferno Amaterasu", "&7{0}", armorHolder.getName());
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 140)));
    armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(armorHolder, player)).forEach(this::trapPlayer);
  }
  
  public void onDamaged(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {
    if (!RandomUtil.getChance(5.0D))
      return; 
    Cooldown cooldown = this.heatwaveCd.get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("flameCloakStarItem")).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&6&lInferno Heatwave", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      this.heatwaveCd.put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(45, 80)));
      return;
    } 
    sendAbilityMessage(armorHolder, "&6&lInferno Heatwave", "{0}", armorHolder.getName());
    this.heatwaveCd.put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(45, 80)));
    armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(armorHolder, player)).forEach(player -> {
          EntityUtil.pushAwayEntity(armorHolder, player, 2.5D);
          player.damage(RandomUtil.getRandInt(10, 16));
        });
  }
  
  public void trapPlayer(final Player player) {
    final Location location = player.getLocation().add(0.0D, 0.5D, 0.0D);
    location.setX(location.getBlockX() + 0.5D);
    location.setZ(location.getBlockZ() + 0.5D);
    if (location.getBlock().getType() == Material.AIR) {
      location.getBlock().setType(Material.WEB);
      webs.add(location.getBlock().getLocation());
      player.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
      int radius = 2;
      final Location cornerOne = new Location(location.getWorld(), location.getX() - radius, location.getY() - radius, location.getZ() - radius);
      final Location cornerTwo = new Location(location.getWorld(), location.getX() + radius, location.getY() + radius, location.getZ() + radius);
      new BukkitRunnable() {
          private int ticks;
          
          public void run() {
            if (this.ticks++ < 6 && !player.isDead() && player.isValid() && player.getWorld().equals(location.getWorld()) && LocUtil.canPvp(player, player.getLocation())) {
              List<Vector> vectors = InfernoSet.getHollowCube(cornerOne, cornerTwo);
              for (Vector vector : vectors)

              RunnableBuilder.bind(() -> player.damage(6.0D)).runSync();
            } else {
              RunnableBuilder.forPlugin(ArmorSetPlugin.getInstance()).with(() -> location.getBlock().setType(Material.AIR)).runSync();
              cancel();
            } 
          }
        }.runTaskTimerAsynchronously(ArmorSetPlugin.getInstance(), 0L, 20L);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */