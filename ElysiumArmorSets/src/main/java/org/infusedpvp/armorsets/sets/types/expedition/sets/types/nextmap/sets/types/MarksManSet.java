package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.commons.utils.StringUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ArmorCrystal(name = "Marksmen", incoming = 0.0D, outgoing = 0.0D, abilityChance = 0.0D)
public class MarksManSet extends ArmorSet implements Listener {
  public static Map<String, Long> getMarkedPlayers() {
    return markedPlayers;
  }
  
  private static final Map<String, Long> markedPlayers = new ConcurrentHashMap<>();
  
  public static Map<String, Set<Pair<String, Long>>> getMarkedBy() {
    return markedBy;
  }
  
  private static final Map<String, Set<Pair<String, Long>>> markedBy = new HashMap<>();
  
  private final String display;
  
  public MarksManSet(DefaultConfig defaultConfig) {
    super("Marksman", "&a&lMarksman", ChatColor.GREEN, new ItemBuilder(Material.BOW), defaultConfig.getArmorOutgoing("marksman"), defaultConfig.getArmorIncoming("marksman"), 0.0D, 0.0D);
    this.display = StringUtil.color(getDisplayName());
  }
  
  public static boolean isMarked(Player player) {
    return (getMarkedPlayers().containsKey(player.getName()) && getMarkedPlayers().get(player.getName()) > System.currentTimeMillis());
  }
  
  public void onUnEquip(Player player) {
    player.removePotionEffect(PotionEffectType.SPEED);
  }
  
  public void onEquip(Player player) {
    EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.SWORD || armorPiece == ArmorPiece.AXE)
      return null; 
    if (armorPiece == ArmorPiece.BOW)
      return new ItemBuilder(Material.BOW).name(StringUtil.color(getPieceName(armorPiece))).enchantment(Enchantment.ARROW_DAMAGE, 5).enchantment(Enchantment.DURABILITY, 3).enchantment(Enchantment.ARROW_FIRE, 2).enchantment(Enchantment.ARROW_INFINITE, 1).name(StringUtil.format(this.display, getPieceName(armorPiece))).lore(" ", "&aPerks", "&a❙ &fPermanent Speed III effect.", "&a❙ &fArcher Marks deal 25% extra damage.", "&a❙ &fEnemy bows deal 25% less damage.", " ", "&aRight Click to view this armor set");
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore(" ", "&7&oHave an eye of an eagle? Become a", "&7&omarksman with this armorset", "", "&a&lMARKSMAN SET BONUS", "&f • Permanent Speed III effect.", "&f • Archer Marks deal 25% extra damage.", "&f • Enemy bows deal 25% less damage.", "&7&o(Must wear all 4 peices)", ""), getInternalName());
  }
  
  public void onProjectile(Player armorHolder, LivingEntity shot, EntityDamageByEntityEvent event) {
    if (event.getEntity() instanceof Player && event.getDamager() instanceof Arrow) {
      Arrow arrow = (Arrow)event.getDamager();
      Player victim = (Player)event.getEntity();
      if (!(arrow.getShooter() instanceof Player))
        return; 
      Player shooter = (Player)arrow.getShooter();
      float pullback = arrow.getMetadata("Pullback").get(0).asFloat();
      Location shotFrom = (Location)arrow.getMetadata("ShotFromDistance").get(0).value();
      double distance = shotFrom.distance(victim.getLocation());
      if (pullback >= 0.5F && !victim.hasMetadata("immune_archer")) {
        shooter.sendMessage(ChatColor.YELLOW + "[" + ChatColor.BLUE + "Arrow Range" + ChatColor.YELLOW + " (" + ChatColor.RED + (int)distance + ChatColor.YELLOW + ")] " + ChatColor.GOLD + "Marked player for " + '\007' + " seconds.");
        if (!isMarked(victim))
          victim.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "Marked! " + ChatColor.YELLOW + "An archer has shot you and marked you (+20% damage) for " + '\007' + " seconds."); 
        getMarkedPlayers().put(victim.getName(), System.currentTimeMillis() + 7000L);
        getMarkedBy().putIfAbsent(shooter.getName(), new HashSet<>());
        (getMarkedBy().get(shooter.getName())).add(new Pair(victim.getName(), System.currentTimeMillis() + 7000L));
      } else {
        shooter.sendMessage(ChatColor.YELLOW + "[" + ChatColor.BLUE + "Arrow Range" + ChatColor.YELLOW + " (" + ChatColor.RED + (int)distance + ChatColor.YELLOW + ")] " + ChatColor.RED + "Bow wasn't fully drawn back. " + ChatColor.BLUE + ChatColor.BOLD + "(0.5 hearts)");
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getEntity() instanceof Player) {
      Player player = (Player)event.getEntity();
      if (isMarked(player)) {
        Player damager = null;
        if (event.getDamager() instanceof Player) {
          damager = (Player)event.getDamager();
        } else if (event.getDamager() instanceof Projectile && ((Projectile)event.getDamager()).getShooter() instanceof Player) {
          damager = (Player)((Projectile)event.getDamager()).getShooter();
        } 
        if (damager != null && !canUseMark(damager, player))
          return; 
        event.setDamage(event.getDamage() * 1.2D);
      } 
    } 
  }
  
  @EventHandler
  public void onEntityShootBow(EntityShootBowEvent event) {
    event.getProjectile().setMetadata("ShotFromDistance", new FixedMetadataValue(ArmorSetPlugin.getInstance(), event.getProjectile().getLocation()));
    event.getProjectile().setMetadata("Pullback", new FixedMetadataValue(ArmorSetPlugin.getInstance(), event.getForce()));
  }
  
  private boolean canUseMark(Player player, Player victim) {
    if (markedBy.containsKey(player.getName()))
      for (Pair<String, Long> pair : markedBy.get(player.getName())) {
        if (victim.getName().equals(pair.getKey()) && pair.getValue() > System.currentTimeMillis())
          return false; 
      }  
    return true;
  }
  
  public void onDamaged(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Projectile)
      event.setDamage(Math.max(0.0D, event.getDamage() - event.getDamage() * 0.25D)); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */