package org.infusedpvp.inventorypets.pets;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.FounderPetUtils;

public class FounderPet extends InventoryPet {
  public FounderPet() {
    super("Founder", "Founder", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODE3ZGRmZjEzOTgyYWQwZTEzMWNmMTAxZTAwYjM0MDJhNDE1OWU2MTYyZjAxZjU5OTcxZjE5YTRmZjNmMTZkNyJ9fX0");
    setPetTier(PetTier.NONE);
    setType(PetType.BOTH);
    setDescription("Utilize the abilities of ALL passive and active pets to your liking!");
    setCooldownString("&7&o(Shift Right-Click to select pets)");
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmQzZWE5NmZhYjlmZTJiMDk2N2JlMmQ2MTE4YzRhYWUyOGVhY2FhODYwOTg0NTI1MjBkMmRkOTE3MDkwZjc3ZCJ9fX0=");
  }
  
  public int getCooldown(int level) {
    return 0;
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Collections.singletonList("&f101 ➟ 150 &7- &fShiny Pet versions will activate");
  }
  
  public void applyActiveEffect(Player player, int level) {
    for (InventoryPet pet : FounderPetUtils.getAllPets(player).stream().filter(pet -> (pet.getType() == PetType.ACTIVE)).collect(Collectors.toList())) {
      if (pet.tryCooldown(player, level)) {
        pet.applyActiveEffect(player, level);
        pet.applyCooldown(player, level);
      } 
    } 
  }
  
  public void applyPassiveEffect(Player player, int level) {
    for (InventoryPet pet : FounderPetUtils.getAllPets(player).stream().filter(pet -> (pet.getType() == PetType.PASSIVE)).collect(Collectors.toList()))
      pet.applyPassiveEffect(player, level); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */