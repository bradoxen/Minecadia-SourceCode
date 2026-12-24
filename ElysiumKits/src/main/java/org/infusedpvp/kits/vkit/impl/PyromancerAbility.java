package org.infusedpvp.kits.vkit.impl;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;
import org.infusedpvp.kits.vkit.tasks.PyromancerAbilityTask;

public class PyromancerAbility extends VKitAbility implements Listener {
  public PyromancerAbility() {
    super("Pyromancer");
  }
  
  public List<String> getAbilityLore() {
    return Arrays.asList("", "&7Shift left click to obtain the ability to", "&7spread cubes of fire around.");
  }
  
  public String getDisplayName() {
    return "&6&lPyromancer&r";
  }
  
  public void useAbility(Player user) {
    sendMessage(user, "&6&l* Pyromancer");
    new PyromancerAbilityTask(user, 7).runTaskTimer(KitsPlugin.getInstance(), 10L, 10L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */