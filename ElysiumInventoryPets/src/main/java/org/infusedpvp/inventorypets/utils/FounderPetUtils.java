package org.infusedpvp.inventorypets.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.data.FounderPetConfig;
import org.infusedpvp.inventorypets.pets.InventoryPet;

public class FounderPetUtils {
  public static void storePet(Player player, InventoryPet pet) {
    FounderPetConfig config = PetsPlugin.getInstance().getFounderPetConfig();
    String playerUUIDString = player.getUniqueId().toString();
    List<String> strings = config.config.getStringList(playerUUIDString);
    strings.add(pet.getInternalName());
    config.reload();
    config.config.set(playerUUIDString, strings);
    config.save();
  }
  
  public static void removePet(Player player, InventoryPet pet) {
    FounderPetConfig config = PetsPlugin.getInstance().getFounderPetConfig();
    List<String> strings = config.config.getStringList(player.getUniqueId().toString());
    strings.remove(pet.getInternalName());
    config.reload();
    config.config.set(player.getUniqueId().toString(), strings);
    config.save();
  }
  
  public static boolean hasPet(Player player, InventoryPet pet) {
    FounderPetConfig config = PetsPlugin.getInstance().getFounderPetConfig();
    return config.getStringList(player.getUniqueId().toString()).contains(pet.getInternalName());
  }
  
  public static List<InventoryPet> getAllPets(Player player) {
    FounderPetConfig config = PetsPlugin.getInstance().getFounderPetConfig();
    List<InventoryPet> pets = new ArrayList<>();
    for (String s : config.getStringList(player.getUniqueId().toString())) {
      InventoryPet pet = PetsPlugin.getInstance().getPetRegistry().getByName(s);
      if (pet != null)
        pets.add(pet); 
    } 
    return pets;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */