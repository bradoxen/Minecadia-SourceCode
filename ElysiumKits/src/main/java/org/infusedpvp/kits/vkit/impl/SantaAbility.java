package org.infusedpvp.kits.vkit.impl;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;

public class SantaAbility extends VKitAbility implements Listener {
  public SantaAbility() {
    super("Santa");
  }
  
  public List<String> getAbilityLore() {
    return Arrays.asList("", "&7Shift left click to shoot an explosive snowball", "&7to disable pets in the landing radius.");
  }
  
  public String getDisplayName() {
    return "&c&lSanta&r";
  }
  
  public void useAbility(Player user) {
    sendMessage(user, "&c&l* Santa");
    Snowball snowball = user.launchProjectile(Snowball.class);
    snowball.setMetadata("santaSnowball", new FixedMetadataValue(KitsPlugin.getInstance(), user.getUniqueId()));
  }
  
  @EventHandler
  public void onProjectileHit(ProjectileHitEvent event) {
    if (event.getEntity() instanceof Snowball) {
      Snowball snowball = (Snowball)event.getEntity();
      if (snowball.hasMetadata("santaSnowball")) {
        Player shooter = Bukkit.getPlayer(snowball.getMetadata("santaSnowball").get(0).asString());
        if (shooter == null)
          return; 
        for (Entity effected : snowball.getNearbyEntities(10.0D, 10.0D, 10.0D)) {
          if (!(effected instanceof Player))
            continue; 
          Player effectedPlayer = (Player)effected;
          if (effectedPlayer.equals(shooter))
            continue; 
          if (FactionUtil.isAlly(shooter, effectedPlayer))
            continue; 
          effectedPlayer.sendMessage(KitsPlugin.prefixVKit("You have been affected by &f{0}'s&7 &cSanta&f VKit&7!", shooter.getName()));
          effectedPlayer.setMetadata("lockdowned", new FixedMetadataValue(PetsPlugin.getInstance(), true));
          RunnableBuilder.bind(() -> {
                effectedPlayer.sendMessage(KitsPlugin.prefixVKit("You have broken through &f{0}'s& &cSanta&7 VKit and have saved your pets&7!", shooter.getName()));
                effectedPlayer.removeMetadata("lockdowned", PetsPlugin.getInstance());
              }).runSyncLater(400L);
        } 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */