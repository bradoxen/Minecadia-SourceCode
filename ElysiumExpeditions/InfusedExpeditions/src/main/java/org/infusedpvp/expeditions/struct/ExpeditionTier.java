package org.infusedpvp.expeditions.struct;

import java.util.Arrays;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.LootTable;
import org.infusedpvp.modules.profiles.Profile;

public enum ExpeditionTier {
  EXPEDITION_TIER_I(ExpeditionType.UNCHARTED_ISLES, "Island #1", ChatColor.WHITE, DyeColor.WHITE, 0),
  EXPEDITION_TIER_II(ExpeditionType.UNCHARTED_ISLES, "Island #2", ChatColor.GRAY, DyeColor.GRAY, 20),
  EXPEDITION_TIER_III(ExpeditionType.UNCHARTED_ISLES, "Island #3", ChatColor.GREEN, DyeColor.GREEN, 40),
  EXPEDITION_TIER_IV(ExpeditionType.UNCHARTED_ISLES, "Island #4", ChatColor.AQUA, DyeColor.LIGHT_BLUE, 60),
  EXPEDITION_TIER_V(ExpeditionType.UNCHARTED_ISLES, "Island #5", ChatColor.GOLD, DyeColor.ORANGE, 80),
  EXPEDITION_TIER_VI(ExpeditionType.UNCHARTED_ISLES, "Island #6", ChatColor.LIGHT_PURPLE, DyeColor.PURPLE, 100);
  
  private final DyeColor color;
  
  private final ExpeditionType type;
  
  private final ChatColor chatColor;
  
  private final String friendlyName;
  
  private final int requirementLevel;
  
  private Location toGo;
  
  public DyeColor getColor() {
    return this.color;
  }
  
  public ExpeditionType getType() {
    return this.type;
  }
  
  public ChatColor getChatColor() {
    return this.chatColor;
  }
  
  public String getFriendlyName() {
    return this.friendlyName;
  }
  
  public int getRequirementLevel() {
    return this.requirementLevel;
  }
  
  public Location getToGo() {
    return this.toGo;
  }
  
  ExpeditionTier(ExpeditionType type, String friendlyName, ChatColor chatColor, DyeColor color, int requirementLevel) {
    this.color = color;
    this.type = type;
    this.friendlyName = friendlyName;
    this.chatColor = chatColor;
    this.requirementLevel = requirementLevel;
  }
  
  public static ExpeditionTier fromName(String name) {
    return Arrays.stream(values()).filter(tier -> tier.name().equals(name)).findFirst().orElse(null);
  }
  
  public boolean meetsRequirement(Profile profile) {
    return (profile.getExpeditionLevels() >= this.requirementLevel);
  }
  
  public LootTable getLootTable() {
    return LootManagerPlugin.getInstance().getLootTableManager().findLootTable(name());
  }
  
  public void setToGo(Location toGo) {
    this.toGo = toGo;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */