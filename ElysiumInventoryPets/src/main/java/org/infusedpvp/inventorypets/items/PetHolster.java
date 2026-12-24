package org.infusedpvp.inventorypets.items;

import com.google.common.collect.Lists;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetBuilder;

public class PetHolster {
  public static List<InventoryPet> getDisallowed() {
    return disallowed;
  }
  
  private static final List<InventoryPet> disallowed = Lists.newArrayList(PetsPlugin.getInstance().getPetRegistry().getByName("Experience"));
  
  private final List<PetBuilder> pets = new ArrayList<>();
  
  private final ItemBuilder builder = new ItemBuilder(Material.CAULDRON_ITEM);
  
  public static ItemStack build(ItemStack item, List<PetBuilder> pets) {
    boolean isCollared = PetCollar.hasCollar(item);
    ItemBuilder builder = new ItemBuilder(item);
    builder.name("&8&l» &e&lPet Holster &8&l«");
    builder.clearLore();
    builder.lore("", "&b• &7This item allows you to use multiple pets together", "&b• &7and use them simultaneously while in PvP!", "", "&e&lPets Attached &7(" +

          pets.size() + " Pets)", "");
    int iter = 1;
    for (PetBuilder pet : pets)
      builder.lore("&b• &f#" + iter++ + " &7- " + pet.getPet().getPetTier().getColor() + "&l" + pet.getPet().getDisplayName() + " Pet &7[Level " + pet.getLevel() + "]");
    Arrays.asList("", "&c&lNote&c: This will stack &c&nALL&c effects from both", "&cpets, including the increased damage values.", "", "&b&lLEFT-CLICK &7to activate the selected pets.", "&b&lSHIFT-RIGHT-CLICK &7to edit selected pets.")
      
      .forEach(builder::lore);
    NBTItem nbtItem = new NBTItem(builder);
    StringBuilder serializedPets = new StringBuilder();
    for (PetBuilder pet : pets)
      serializedPets.append(pet.getPet().getInternalName()).append(":")
        .append(pet.getLevel()).append(":")
        .append(pet.getExp()).append(":")
        .append(pet.isLeashed()).append(";"); 
    nbtItem.setString("petHolsterUUID", UUID.randomUUID().toString());
    nbtItem.setString("petHolster", serializedPets.toString());
    if (isCollared) {
      ItemStack newest = nbtItem.getItem();
      PetCollar.applyToItem(newest);
      return newest;
    } 
    return nbtItem.getItem();
  }

  public static List<PetBuilder> getPets(ItemStack itemStack) {
    if (!isPetHolster(itemStack))
      return null; 
    NBTItem item = new NBTItem(itemStack);
    String serializedPets = item.getString("petHolster");
    if (serializedPets.isEmpty())
      return Lists.newArrayList(); 
    return Arrays.stream(serializedPets.split(";"))
      .map(s -> {
          String[] splitter = s.split(":");
          if (splitter.length < 4)
            return null; 
          return new PetBuilder(PetsPlugin.getInstance().getPetRegistry().getByName(splitter[0]), 
              Integer.parseInt(splitter[1]), 
              Integer.parseInt(splitter[2]), 
              Boolean.parseBoolean(splitter[3]), false, false);
        }).filter(Objects::nonNull)
      .collect(Collectors.toList());
  }
  
  public static boolean isPetHolster(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() != Material.CAULDRON_ITEM)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return item.hasKey("petHolster");
  }
  
  public static ItemStack build() {
    ItemBuilder builder = new ItemBuilder(Material.CAULDRON_ITEM);
    builder.name("&8&l» &e&lPet Holster &8&l«");
    builder.lore("", "&b• &7This item allows you to use multiple pets together", "&b• &7and use them simultaneously while in PvP!", "", "&e&lPets Attached &7(0 Pets)", "&b• &f#1 &7- &fEmpty", "&b• &f#2 &7- &fEmpty", "", "&c&lNote&c: This will stack &c&nALL&c effects from both", "&cpets, including the increased damage values.",
            "", "&b&lLEFT-CLICK &7to activate the selected pets.", "&b&lSHIFT-RIGHT-CLICK &7to edit selected pets.");
    NBTItem item = new NBTItem(builder);
    item.setString("petHolster", "");
    item.setString("petHolsterUUID", UUID.randomUUID().toString());
    return item.getItem();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */