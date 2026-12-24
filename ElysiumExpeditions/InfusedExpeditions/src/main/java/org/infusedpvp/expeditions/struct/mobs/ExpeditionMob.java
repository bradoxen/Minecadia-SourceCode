package org.infusedpvp.expeditions.struct.mobs;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public abstract class ExpeditionMob {
  private final String name;
  
  private final ChatColor color;
  
  private final ExpeditionTier tier;
  
  private final double maxHealth;
  
  private final Set<ExpeditionMobAbility> abilities;
  
  private int slot;
  
  public ExpeditionMob(String name, ExpeditionTier tier, double maxHealth) {
    this(name, tier, tier.getChatColor(), maxHealth);
  }
  
  public ExpeditionMob(String name, ExpeditionTier tier, ChatColor color, double maxHealth) {
    this.name = name;
    this.color = color;
    this.tier = tier;
    this.maxHealth = maxHealth;
    this.abilities = new LinkedHashSet<>();
  }
  
  public String getDisplayName() {
    return this.color + ChatColor.BOLD.toString() + this.name + ChatColor.GRAY + ChatColor.BOLD + " Creature";
  }
  
  public void addAbility(ExpeditionMobAbility... abilities) {
    if (abilities == null)
      return; 
    for (ExpeditionMobAbility ability : abilities) {
      if (ability instanceof Listener)
        Bukkit.getServer().getPluginManager().registerEvents((Listener)ability, ExpeditionPlugin.getInstance());
      this.abilities.add(ability);
    } 
  }
  
  public void setFlags(LivingEntity bukkitEntity) {
    bukkitEntity.setMetadata("summoned_mob", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMetadata("SKIP_CLEANUP", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMetadata("expedition_mob", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMaxHealth(getMaxHealth());
    bukkitEntity.setHealth(bukkitEntity.getMaxHealth());
    bukkitEntity.setNoDamageTicks(0);
    bukkitEntity.setCanPickupItems(false);
    bukkitEntity.setRemoveWhenFarAway(false);
  }
  
  public void setFlagsForRider(LivingEntity bukkitEntity) {
    bukkitEntity.setMetadata("summoned_mob", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setMetadata("SKIP_CLEANUP", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this));
    bukkitEntity.setNoDamageTicks(0);
    bukkitEntity.setCanPickupItems(false);
    bukkitEntity.setRemoveWhenFarAway(false);
  }
  
  public String getName() {
    return this.name;
  }
  
  public ChatColor getColor() {
    return this.color;
  }
  
  public ExpeditionTier getTier() {
    return this.tier;
  }
  
  public double getMaxHealth() {
    return this.maxHealth;
  }
  
  public ItemStack getSkull(String texture) {
    return new ItemBuilder(Material.SKULL_ITEM, (byte)SkullType.PLAYER.ordinal()).texture(texture);
  }
  
  public ItemStack getBuilder() {
    ItemBuilder builder = new ItemBuilder(getDisplayStack()).name(getColor() + ChatColor.BOLD.toString() + getName() + " &7&lCreature");
    builder.lore("");
    for (String s : StringUtil.formatLore(getDescription()))
      builder.lore(s); 
    builder.lore("");
    builder.lore(getColor() + "XP: &f" + getExpGiven());
    builder.lore(getColor() + "Max Health: &f" + getMaxHealth() + "&c❤");
    builder.lore(getColor() + "Abilities:");
    for (ExpeditionMobAbility ability : this.abilities) {
      builder.lore("&f • " + ability.getName() + " &7- " + ability.getType().getDisplayName());
      builder.lore("    &7" + ability.getDescription());
    } 
    builder.lore("");
    return builder;
  }
  
  public ItemStack getSecondBuilder() {
    ItemBuilder builder = new ItemBuilder(getBuilder());
    builder.lore("&f&o&nLeft click&7 this glass pane to");
    builder.lore("&7show all of the rewards that");
    builder.lore("&7you can get from this creature.");
    builder.lore("");
    return builder;
  }
  
  public int getSlot() {
    return this.slot;
  }
  
  public void setSlot(int slot) {
    this.slot = slot;
  }
  
  public void onAttackAbility(EntityDamageByEntityEvent event) {
    Set<ExpeditionMobAbility> abilities = this.abilities.stream().filter(expeditionMobAbility -> (expeditionMobAbility.getType() == ExpeditionMobAbilityType.OFFENSE)).collect(Collectors.toSet());
    tryProcAbilities(abilities, event);
  }
  
  public void onDefenseAbility(EntityDamageByEntityEvent event) {
    Set<ExpeditionMobAbility> abilities = this.abilities.stream().filter(expeditionMobAbility -> (expeditionMobAbility.getType() == ExpeditionMobAbilityType.DEFENSE)).collect(Collectors.toSet());
    tryProcAbilities(abilities, event);
  }
  
  private void tryProcAbilities(Set<ExpeditionMobAbility> abilities, Event event) {
    abilities.stream().filter(ExpeditionMobAbility::activate).forEach(expeditionMobAbility -> expeditionMobAbility.execute(this, event));
  }
  
  public Set<ExpeditionMobAbility> getAbilities() {
    return this.abilities;
  }
  
  public abstract String getDescription();
  
  public abstract ItemStack getDisplayStack();
  
  public abstract LivingEntity spawn(Location paramLocation);
  
  public abstract int getExpGiven();
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */