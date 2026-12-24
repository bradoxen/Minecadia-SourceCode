package org.infusedpvp.kits.vkit.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;

public class ShadeWalkerAbility extends VKitAbility implements Listener {
  public ShadeWalkerAbility() {
    super("ShadeWalker");
  }
  
  public List<String> getAbilityLore() {
    return Arrays.asList("", "&7Shift left click to obtain the ability to", "&7spectral for 8 seconds and harness a", "&7back stab ability.");
  }
  
  public String getDisplayName() {
    return "&d&lShade Walker&r";
  }
  
  public void useAbility(Player user) {
    sendMessage(user, "&d&l* Shade Walker");
    user.setMetadata("shadeWalker", new FixedMetadataValue(KitsPlugin.getInstance(), true));
    Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
    players.removeIf(player -> player.hasMetadata("see_through_shade"));
    players.removeIf(player -> (player == user));
    players.forEach(player -> player.hidePlayer(user));
    RunnableBuilder.bind(() -> {
          players.stream().filter(player -> !player.hasMetadata("vanish")).forEach(player -> player.showPlayer(user));
          user.removeMetadata("shadeWalker", ArmorSetPlugin.getInstance());
        }).runAsyncLater(160L);
  }
  
  @EventHandler
  public void onPlayerAttack(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return;

    if (!(event.getDamager() instanceof Player))
      return;

    Player victim = (Player)event.getEntity();
    Player attacker = (Player)event.getDamager();

    if (!attacker.hasMetadata("shadeWalker"))
      return;

    Vector victimPosition = victim.getLocation().toVector();
    Vector attackerPosition = attacker.getLocation().toVector();
    Vector victimFacingDirection = victim.getLocation().getDirection();
    Vector vectorToAttacker = attackerPosition.subtract(victimPosition).normalize();

    double angle = victimFacingDirection.angle(vectorToAttacker);

    if (angle < Math.toRadians(60.0D)) {
      attacker.sendMessage(KitsPlugin.prefixVKit("You have &cback stabbed &f{0}&7!", victim.getName()));
      event.setDamage(event.getDamage() * 1.17D);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */