package org.infusedpvp.armorsets.sets.types.nextmap;

import com.massivecraft.factions.util.CC;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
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
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;

@ArmorCrystal(name = "Enforcer", lore = {""}, outgoing = 2.5D, incoming = 5.0D)
public class EnforcerSet extends ArmorSet {
  private final Map<UUID, Double> originalDamages = new HashMap<>();
  
  private final Map<UUID, Double> playerDamageIncrease = new HashMap<>();
  
  public EnforcerSet() {
    super("Enforcer", "&2&lEnforcer", ChatColor.DARK_GREEN, new ItemBuilder(Material.DIAMOND_AXE), 10.0D, 15.0D, 5.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.SWORD || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.AXE)
      return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&2&lEffects:", "&f • Deal an extra 5% damage to all enemies.", ""), getInternalName());
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(CC.translate(getPieceName(armorPiece))).lore("", "&7&oTired of lawlessness in the arena?", "&7&oWant to take control and dominate your foes?", "&7&oThe Enforcer set empowers you with", "&7&orelentless authority and unstoppable might.", "", "&2&lEffects:", "&f • Deal an extra 20% damage to all enemies.", "&f • Enjoy a 15% damage reduction from all enemies.", "&f • Enforcer's Domination ability.",
            "", "&2&lAbility:", "&fUnleash a powerful aura that debuffs enemies' damage", "&fand boosts your power for 10 seconds.", ""), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &2&lEnforcer Visor &8«";
      case CHESTPLATE:
        return "&8» &2&lEnforcer Plate &8«";
      case LEGGINGS:
        return "&8» &2&lEnforcer Guards &8«";
      case BOOTS:
        return "&8» &2&lEnforcer Treads &8«";
      case AXE:
        return "&8» &2&lEnforcer Cleaver &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.setMetadata("enforcerSet", new FixedMetadataValue(ArmorSetPlugin.getInstance(), true));
  }
  
  public void onUnEquip(Player player) {
    player.removeMetadata("enforcerSet", ArmorSetPlugin.getInstance());
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Optional<Player> hasKingslayer = armorHolder.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, armorHolder)).filter(player -> player.hasMetadata("kingslayer")).findAny();
    if (!FounderShard.hasFounderShardEquipped(armorHolder) && hasKingslayer.isPresent()) {
      sendAbilityMessage(armorHolder, "&2&lEnforcer's Domination", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", armorHolder.getName(), hasKingslayer.get().getName());
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 160)));
      return;
    } 
    double PLAYER_DAMAGE_INCREASE = 0.3D;
    this.playerDamageIncrease.put(armorHolder.getUniqueId(), PLAYER_DAMAGE_INCREASE);
    int AURA_RADIUS = 10;
    List<Entity> nearbyEntities = armorHolder.getNearbyEntities(AURA_RADIUS, AURA_RADIUS, AURA_RADIUS);
    for (Entity entity : nearbyEntities) {
      if (entity instanceof Player && entity != armorHolder) {
        Player enemy = (Player)entity;
        double ENEMY_DAMAGE_REDUCTION = 0.1D;
        this.originalDamages.put(enemy.getUniqueId(), ENEMY_DAMAGE_REDUCTION);
        enemy.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&2&l * Enforcer's Domination &7You will deal &c10% less&7 damage for 10 seconds!"), false));
      } 
    } 
    int DURATION = 10;
    Bukkit.getScheduler().scheduleSyncDelayedTask(ArmorSetPlugin.getInstance(), () -> {
          armorHolder.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&2&l * Enforcer's Domination &7This has worn off, your rage has settled!"), false));
          for (UUID uuid : this.originalDamages.keySet()) {
            Player enemy = Bukkit.getPlayer(uuid);
            if (enemy != null)
              enemy.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&2&l * Enforcer's Domination &7This has worn off, {0} has calmed!", armorHolder.getName()), false));
          } 
          this.originalDamages.clear();
          this.playerDamageIncrease.clear();
        }, DURATION * 20L);
    getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(120, 160)));
  }
  
  @EventHandler
  public void onPlayerDamage(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
      Player damager = (Player)event.getDamager();
      Player target = (Player)event.getEntity();
      if (this.playerDamageIncrease.containsKey(damager.getUniqueId())) {
        double increase = this.playerDamageIncrease.get(damager.getUniqueId());
        event.setDamage(event.getDamage() * (1.0D + increase));
      } 
      if (this.originalDamages.containsKey(target.getUniqueId())) {
        double reduction = this.originalDamages.get(target.getUniqueId());
        event.setDamage(event.getDamage() * (1.0D - reduction));
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */