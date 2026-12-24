package org.infusedpvp.modules.modules.types;

import com.google.common.collect.Lists;
import java.util.List;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.utils.FlightUtils;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.struct.DeathMessages;

@ModuleInfo(getInternalName = "DEATH_KD")
public class PlayerDeathModule extends Module implements Listener {
  private final List<String> killWords = Lists.newArrayList("murders", "slays", "kills", "slaps", "claps", "ran");
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onEntityDeath(PlayerDeathEvent event) {
    if (event.getDeathMessage() != null)
      return; 
    EntityDamageEvent.DamageCause damageCause = (event.getEntity().getLastDamageCause() == null) ? EntityDamageEvent.DamageCause.CUSTOM : event.getEntity().getLastDamageCause().getCause();
    String message = null;
    if (damageCause == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
      EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent)event.getEntity().getLastDamageCause();
      if (damageEvent.getDamager() instanceof Player) {
        Player killer = (Player)damageEvent.getDamager();
        Profile kill = ModulesPlugin.getInstance().getProfileManager().getProfile(killer.getUniqueId());
        if (killer.getItemInHand() != null && killer.getItemInHand().getType() != Material.AIR) {
          message = DeathMessages.DEATHMESSAGE_ENTITY_PLAYER.getDef().replace("%item%", ItemNames.lookup(killer.getItemInHand()));
        } else {
          message = DeathMessages.DEATHMESSAGE_ENTITY_PLAYER_NOITEM.getDef();
        } 
        message = message.replace("%killer%", killer.getName()).replace("%killer_kills%", String.valueOf(kill.getKills()));
      } else {
        message = DeathMessages.DEATHMESSAGE_ENTITY_ENTITY.getDef().replace("%killer%", WordUtils.capitalizeFully(damageEvent.getDamager().getType().name().replace("_", " ").toLowerCase()));
      } 
    } else if (damageCause == EntityDamageEvent.DamageCause.PROJECTILE) {
      EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent)event.getEntity().getLastDamageCause();
      if (damageEvent.getDamager() instanceof Projectile) {
        Projectile projectile = (Projectile)damageEvent.getDamager();
        if (projectile.getShooter() instanceof Player) {
          Player damager = (Player)projectile.getShooter();
          Profile shooter = ModulesPlugin.getInstance().getProfileManager().getProfile(damager.getUniqueId());
          double distance = damager.getLocation().distance(event.getEntity().getLocation());
          if (damager.getItemInHand() != null && damager.getItemInHand().getType() != Material.AIR) {
            message = DeathMessages.DEATHMESSAGE_PROJECTILE_PLAYER.getDef().replace("%item%", ItemNames.lookup(damager.getItemInHand())).replace("%distance%", String.valueOf((int)distance));
          } else {
            message = DeathMessages.DEATHMESSAGE_PROJECTILE_PLAYER_NOITEM.getDef();
          } 
          message = message.replace("%killer%", damager.getName()).replace("%killer_kills%", String.valueOf(shooter.getKills()));
        } else {
          message = DeathMessages.DEATHMESSAGE_PROJECTILE_ENTITY.getDef().replace("%killer%", WordUtils.capitalizeFully(((Entity)projectile.getShooter()).getType().name().replace("_", " ").toLowerCase()));
        } 
      } else {
        message = DeathMessages.DEATHMESSAGE_PROJECTILE_ENTITY.getDef().replace("%killer%", "Unknown");
      } 
    } else if (damageCause != null) {
      message = DeathMessages.valueOf("DEATHMESSAGE_" + damageCause.name()).getDef();
    } 
    if (message != null) {
      Player player = event.getEntity();
      Profile dead = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
      message = message.replace("%dead%", player.getName()).replace("%dead_kills%", String.valueOf(dead.getDeaths()));
      if (message.contains("%killWord%"))
        message = message.replace("%killWord%", this.killWords.get(RandomUtil.RANDOM.nextInt(this.killWords.size()))); 
      String finalMessage = message;
      FeatureManager.getInstance().getByClass(NotificationFeature.class).performIfEnabled(NotificationType.DEATH_MESSAGES, other -> other.sendMessage(StringUtil.color(finalMessage)));
      player.getWorld().playSound(player.getLocation(), Sound.SUCCESSFUL_HIT, 1.0F, 1.0F);
    } 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onPlayerDeath(PlayerDeathEvent event) {
    event.setDeathMessage(null);
    if (event.getEntity().getKiller() == null)
      return; 
    Player player = event.getEntity();
    if (!FlightUtils.isInWhitelistedWorld(player))
      return; 
    Player killer = event.getEntity().getKiller();
    Profile victimProfile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    if (victimProfile == null)
      return; 
    Bukkit.getScheduler().runTaskLater(ModulesPlugin.getInstance(), () ->
        killer.sendTitle(new Title(StringUtil.color("&c&lKILLED"), player.getDisplayName(), 5, 15, 5)), 10L);
    Profile killerProfile = ModulesPlugin.getInstance().getProfileManager().getProfile(killer.getUniqueId());
    killerProfile.setKills(killerProfile.getKills() + 1);
    victimProfile.setDeaths(victimProfile.getDeaths() + 1);
    if (player.getWorld().getName().equalsIgnoreCase("arenas"))
      return; 
    player.getWorld().strikeLightningEffect(event.getEntity().getLocation());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */