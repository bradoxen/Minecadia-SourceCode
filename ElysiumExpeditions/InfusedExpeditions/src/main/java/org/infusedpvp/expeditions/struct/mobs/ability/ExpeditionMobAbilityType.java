package org.infusedpvp.expeditions.struct.mobs.ability;

import org.bukkit.ChatColor;

public enum ExpeditionMobAbilityType {
  OFFENSE("Offensive", ChatColor.RED),
  DEFENSE("Defensive", ChatColor.AQUA),
  PASSIVE("Passive", ChatColor.GREEN);
  
  private final String name;
  
  private final ChatColor color;
  
  public String getName() {
    return this.name;
  }
  
  public ChatColor getColor() {
    return this.color;
  }
  
  ExpeditionMobAbilityType(String name, ChatColor color) {
    this.name = name;
    this.color = color;
  }
  
  public String getDisplayName() {
    return this.color + this.name;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */