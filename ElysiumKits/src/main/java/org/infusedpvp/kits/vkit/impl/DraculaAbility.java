package org.infusedpvp.kits.vkit.impl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;

public class DraculaAbility extends VKitAbility implements Listener {
  private final Map<UUID, Cooldown> cooldowns = new HashMap<>();
  
  public DraculaAbility() {
    super("Dracula");
  }
  
  public List<String> getAbilityLore() {
    return Arrays.asList("", "&7Shift left click to obtain the ability to", "&7suck players blood like a vampire.");
  }
  
  public String getDisplayName() {
    return "&4&lDracula&r";
  }
  
  public void useAbility(Player user) {
    sendMessage(user, "&4&l* Dracula");
    user.sendMessage(KitsPlugin.prefixVKit("&7You will now suck &cblood &7from other players!"));
    user.setMetadata("draculaBloodSuck", new FixedMetadataValue(KitsPlugin.getInstance(), true));
    RunnableBuilder.bind(() -> {
          user.sendMessage(KitsPlugin.prefixVKit("Your &c&lBlood Suck&7 ability has ended&7!"));
          user.removeMetadata("draculaBloodSuck", KitsPlugin.getInstance());
        }).runAsyncLater(160L);
  }
  
  @EventHandler
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player))
      return; 
    Player attacker = (Player)event.getDamager();
    Player victim = (Player)event.getEntity();
    if (!attacker.hasMetadata("draculaBloodSuck"))
      return; 
    if (!LocUtil.canPvp(victim, victim.getLocation()))
      return; 
    if (FactionUtil.isAlly(victim, attacker))
      return; 
    Cooldown cooldown = this.cooldowns.get(attacker.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double victimHealth = victim.getHealth();
    if (victimHealth <= 4.0D) {
      attacker.sendMessage(KitsPlugin.prefixVKit("You tried to &c&lBlood Suck &f" + victim.getName() + "&7, but they had no blood left!"));
      return;
    } 
    this.cooldowns.put(attacker.getUniqueId(), new Cooldown(1L));
    int healthGain = RandomUtil.getRandInt(1, 2);
    double newVictimHealth = Math.max(1.0D, victimHealth - healthGain);
    healthGain = (int)(victimHealth - newVictimHealth);
    victim.setHealth(newVictimHealth);
    attacker.setHealth(Math.min(attacker.getMaxHealth(), attacker.getHealth() + healthGain));
    attacker.sendMessage(KitsPlugin.prefixVKit("You have sucked &c-{0}&7 health from &f{1} &7and gained it!", healthGain, victim.getName()));
    victim.sendMessage(KitsPlugin.prefixVKit("&f{0} &7has sucked &c-{1} &7heath from you!", attacker.getName(), healthGain));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */