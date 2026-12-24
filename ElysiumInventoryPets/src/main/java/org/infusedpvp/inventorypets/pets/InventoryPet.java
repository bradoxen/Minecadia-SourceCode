package org.infusedpvp.inventorypets.pets;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.PetUtils;
import org.infusedpvp.inventorypets.utils.SkullUtils;

public abstract class InventoryPet {
  private String internalName;
  
  private String displayName;
  
  private String skinTexture;
  
  private String skinIfMutated;
  
  private PetType type;
  
  private String description;
  
  private int xpIncrementation;
  
  private int maxLevel;
  
  private boolean procing;
  
  private PetTier petTier;
  
  private Map<UUID, Cooldown> cooldowns;
  
  private String cooldownString;
  
  private List<String> buffDisplay;
  
  private boolean canMutate;
  
  private List<String> mutatedBuffDisplay;
  
  public void setInternalName(String internalName) {
    this.internalName = internalName;
  }
  
  public void setDisplayName(String displayName) {
    this.displayName = displayName;
  }
  
  public void setSkinTexture(String skinTexture) {
    this.skinTexture = skinTexture;
  }
  
  public void setSkinIfMutated(String skinIfMutated) {
    this.skinIfMutated = skinIfMutated;
  }
  
  public void setType(PetType type) {
    this.type = type;
  }
  
  public void setDescription(String description) {
    this.description = description;
  }
  
  public void setXpIncrementation(int xpIncrementation) {
    this.xpIncrementation = xpIncrementation;
  }
  
  public void setMaxLevel(int maxLevel) {
    this.maxLevel = maxLevel;
  }
  
  public void setProcing(boolean procing) {
    this.procing = procing;
  }
  
  public void setPetTier(PetTier petTier) {
    this.petTier = petTier;
  }
  
  public void setCooldowns(Map<UUID, Cooldown> cooldowns) {
    this.cooldowns = cooldowns;
  }
  
  public void setCooldownString(String cooldownString) {
    this.cooldownString = cooldownString;
  }
  
  public void setBuffDisplay(List<String> buffDisplay) {
    this.buffDisplay = buffDisplay;
  }
  
  public void setCanMutate(boolean canMutate) {
    this.canMutate = canMutate;
  }
  
  public void setMutatedBuffDisplay(List<String> mutatedBuffDisplay) {
    this.mutatedBuffDisplay = mutatedBuffDisplay;
  }
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public String getSkinTexture() {
    return this.skinTexture;
  }
  
  public String getSkinIfMutated() {
    return this.skinIfMutated;
  }
  
  public PetType getType() {
    return this.type;
  }
  
  public String getDescription() {
    return this.description;
  }
  
  public int getXpIncrementation() {
    return this.xpIncrementation;
  }
  
  public int getMaxLevel() {
    return this.maxLevel;
  }
  
  public boolean isProcing() {
    return this.procing;
  }
  
  public PetTier getPetTier() {
    return this.petTier;
  }
  
  public String getCooldownString() {
    return this.cooldownString;
  }
  
  public List<String> getBuffDisplay() {
    return this.buffDisplay;
  }
  
  public boolean isCanMutate() {
    return this.canMutate;
  }
  
  public List<String> getMutatedBuffDisplay() {
    return this.mutatedBuffDisplay;
  }
  
  public InventoryPet(String internalName, String displayName, String skinTexture) {
    this.internalName = internalName;
    this.displayName = displayName;
    this.skinTexture = skinTexture;
    this.type = PetType.PASSIVE;
    this.xpIncrementation = 1;
    this.procing = true;
    this.canMutate = false;
    this.maxLevel = 5;
    this.petTier = PetTier.COMMON;
    if (this instanceof Listener)
      Bukkit.getServer().getPluginManager().registerEvents((Listener)this, PetsPlugin.getInstance());
  }
  
  public void applyPassiveEffect(Player player, int level) {}
  
  public void applyActiveEffect(Player player, int level) {}
  
  public Map<UUID, Cooldown> getCooldowns() {
    if (this.cooldowns == null)
      this.cooldowns = new HashMap<>(); 
    return this.cooldowns;
  }
  
  public Cooldown getCooldown(Player player, int level) {
    return (getCooldown(level) > 0) ? getCooldowns().get(player.getUniqueId()) : null;
  }
  
  public int getCooldown(int level) {
    return -1;
  }
  
  public boolean hasCooldown(Player player, int level) {
    Cooldown cooldown = getCooldown(player, level);
    return (!player.hasPermission("cooldown.pets.bypass") && cooldown != null && !cooldown.isOver());
  }
  
  public void applyCooldown(Player player, int level) {
    int cooldown = getCooldown(level);
    if (cooldown > 0) {
      if (player.hasMetadata("pokeballBalloon"))
        cooldown = (int)Math.ceil(cooldown * 0.85D); 
      getCooldowns().put(player.getUniqueId(), new Cooldown(cooldown));
      LunarClientAPI.getInstance().sendPacket(player, new LCPacketCooldown(this.internalName, TimeUnit.SECONDS.toMillis(cooldown), Material.SKULL_ITEM.getId()));
    } 
  }
  
  public boolean tryCooldown(Player player, int level) {
    if (hasCooldown(player, level)) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&cYou are still on {0} &ccooldown for {1}.", StringUtil.color(getPetTier().getColor() + "&l" + getDisplayName()), getCooldown(player, level).getFormattedTime()));
      return false;
    } 
    return true;
  }
  
  public ItemStack buildPet(Integer level, Integer exp, boolean petCollar, boolean founderCollar, boolean mutated) {
    ItemBuilder builder = new ItemBuilder((mutated && level >= 100) ? SkullUtils.fromBase64(SkullUtils.Type.ITEM, this.skinIfMutated) : SkullUtils.fromBase64(SkullUtils.Type.ITEM, this.skinTexture));
    builder.name(getPetTier().getColor() + "&l" + getDisplayName() + " Pet &7[Level " + level + "]");
    builder.lore("");
    builder.lore(getType().getDisplay());
    for (String s : StringUtil.formatLore(this.description))
      builder.lore("&f" + ChatColor.stripColor(s)); 
    if (getType() == PetType.ACTIVE)
      builder.lore("&fCooldown: " + StringUtil.color(getCooldownString())); 
    builder.lore("");
    builder.lore("&e&lLevel: " + level);
    builder.lore("&e&lEXP&e: &e&l" + exp + " / " + getExpForLevel(level));
    builder.lore(PetUtils.getProgressBar(exp, getExpForLevel(level), 40, '|', ChatColor.GREEN, ChatColor.RED));
    if (mutated)
      builder.lore("&e&l*&6&l* &e&lS&6&lH&e&lI&6&lN&e&lY &6&l*&e&l*"); 
    NBTItem nbtItem = new NBTItem(builder);
    nbtItem.setString("petType", this.internalName);
    nbtItem.setString("randomKey", UUID.randomUUID().toString());
    nbtItem.setBoolean("mutated", mutated);
    if (!petCollar && !founderCollar)
      return nbtItem.getItem(); 
    if (founderCollar) {
      FounderCollar.applyToItem(nbtItem.getItem());
      return nbtItem.getItem();
    } 
    PetCollar.applyToItem(nbtItem.getItem());
    return nbtItem.getItem();
  }
  
  public int getExpForLevel(int level) {
    return level * 100 + 100;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */