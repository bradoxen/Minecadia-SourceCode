package org.infusedpvp.inventorypets.pets;

import com.google.common.collect.Lists;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import io.netty.util.internal.ConcurrentSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.pets.type.cursed.HellHoundPet;
import org.infusedpvp.inventorypets.pets.type.cursed.ProteinPet;
import org.infusedpvp.inventorypets.pets.type.cursed.SpiritPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.LuckyCharmPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.SnowGolemPet;
import org.infusedpvp.inventorypets.struct.ActivePet;
import org.infusedpvp.inventorypets.struct.PetEgg;
import org.infusedpvp.inventorypets.struct.PetTier;

public class PetManager {
  public List<InventoryPet> getPets() {
    return this.pets;
  }
  
  public Set<ActivePet> getActivePets() {
    return this.activePets;
  }
  
  public Set<InventoryPet> getDisabledPets() {
    return this.disabledPets;
  }
  
  public Set<PetEgg> getHatching() {
    return this.hatching;
  }
  
  private final List<InventoryPet> pets = Lists.newArrayList();
  
  private final Set<ActivePet> activePets = new ConcurrentSet();
  
  private final Set<InventoryPet> disabledPets = new ConcurrentSet();
  
  private final Set<PetEgg> hatching = new ConcurrentSet();
  
  public void registerPet(InventoryPet pet) {
    this.pets.add(pet);
    Bukkit.getConsoleSender().sendMessage(StringUtil.color("&a[InfusedPets] &f" + pet.getInternalName() + " &7has been &aEnabled&7!"));
  }
  
  public boolean isPet(ItemStack item) {
    if (item == null || item.getType().equals(Material.AIR))
      return false; 
    NBTItem wrapper = new NBTItem(item);
    if (!wrapper.hasKey("petType"))
      return false; 
    InventoryPet pet = getByName(wrapper.getString("petType"));
    return (pet != null);
  }
  
  public InventoryPet getByName(String string) {
    return this.pets.stream().filter(pet -> pet.getInternalName().equalsIgnoreCase(string)).findFirst().orElse(null);
  }
  
  public InventoryPet getByItem(ItemStack item) {
    if (item == null || item.getType() == Material.AIR)
      return null; 
    NBTItem wrapper = new NBTItem(item);
    if (item.getType().equals(Material.AIR))
      return null; 
    if (!wrapper.hasKey("petType"))
      return null; 
    return getByName(wrapper.getString("petType"));
  }
  
  public int getLevel(ItemStack itemStack) {
    if (!isPet(itemStack))
      return -1; 
    for (String line : itemStack.getItemMeta().getLore()) {
      if (line.contains("Level:"))
        return Integer.parseInt(ChatColor.stripColor(line.split(" ")[1])); 
    } 
    return -1;
  }
  
  public boolean isMutated(ItemStack itemStack) {
    if (!isPet(itemStack))
      return false; 
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("mutated"))
      return false; 
    return item.getBoolean("mutated");
  }
  
  public List<InventoryPet> getByTier(PetTier tier) {
    List<InventoryPet> pets = Lists.newArrayList();
    for (InventoryPet pet : getPets()) {
      if (pet.getPetTier() == tier)
        pets.add(pet); 
    } 
    return pets;
  }
  
  public PetEgg getEgg(Player player, int slot) {
    return this.hatching.stream().filter(petEgg -> (petEgg.getParent().getUniqueId().equals(player.getUniqueId()) && petEgg.getSlot() == slot)).findFirst().orElse(null);
  }
  
  public int getExperience(ItemStack itemStack) {
    if (!isPet(itemStack))
      return -1; 
    for (String line : itemStack.getItemMeta().getLore()) {
      if (line.contains("EXP"))
        return Integer.parseInt(ChatColor.stripColor(line.split(" ")[1].split("/")[0])); 
    } 
    return -1;
  }
  
  public String holsterPrefix(String string, Object... arguments) {
    return StringUtil.color("&e&lPet Holster &8⤖ &7" + StringUtil.colorFormat(string, arguments));
  }
  
  public String prefix(String string, Object... arguments) {
    return StringUtil.color("&b&lPets &8➼ &7" + StringUtil.colorFormat(string, arguments));
  }
  
  public void upgradePet(Player player, ItemStack itemStack, int amount) {
    ItemMeta newMeta;
    if (!isPet(itemStack))
      return; 
    InventoryPet pet = getByItem(itemStack);
    if (pet == null)
      return; 
    int level = getLevel(itemStack);
    if ((!isMutated(itemStack) && level == 100) || (isMutated(itemStack) && level == 150))
      return; 
    boolean a = PetCollar.hasCollar(itemStack);
    boolean b = FounderCollar.hasCollar(itemStack);
    boolean c = isMutated(itemStack);
    int exp = getExperience(itemStack) + amount;
    if (exp >= pet.getExpForLevel(level)) {
      newMeta = pet.buildPet(level + 1, 0, a, b, c).getItemMeta();
      player.playEffect(EntityEffect.VILLAGER_HAPPY);
      player.sendMessage(prefix("&7Your {0} Pet&7 has been upgraded to level &b{1}&7!", StringUtil.color(pet.getPetTier().getColor() + "&l" + pet.getDisplayName()), level + 1));
    } else {
      newMeta = pet.buildPet(level, exp, a, b, c).getItemMeta();
    } 
    itemStack.setItemMeta(newMeta);
  }
  
  public InventoryPet getRandomPet(PetTier petTier) {
    List<InventoryPet> pets = getPets().stream().filter(inventoryPet -> (inventoryPet.getPetTier() == petTier)).collect(Collectors.toList());
    if (petTier == PetTier.CURSED) {
      pets.removeIf(pet -> (pet instanceof HellHoundPet || pet instanceof ProteinPet || pet instanceof SpiritPet));
    } else if(petTier == PetTier.SEASONAL) {
      pets.removeIf(pet -> (pet instanceof LuckyCharmPet || pet instanceof SnowGolemPet));
    }

    return pets.get(ThreadLocalRandom.current().nextInt(pets.size()));
  }
  
  public ActivePet getActivePet(Player player, int slot) {
    return this.activePets.stream().filter(activePet -> (activePet.getOwner() == player && activePet.getSlot() == slot)).findFirst().orElse(null);
  }
  
  public boolean hasUUID(ItemStack item) {
    return new NBTItem(item).hasKey("petIdentifier");
  }
  
  public UUID getUUID(ItemStack item) {
    if (!hasUUID(item))
      return null; 
    return new NBTItem(item).getObject("petIdentifier", UUID.class);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */