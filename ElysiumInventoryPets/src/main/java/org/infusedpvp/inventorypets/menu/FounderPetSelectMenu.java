package org.infusedpvp.inventorypets.menu;

import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetBuilder;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.FounderPetUtils;
import org.infusedpvp.inventorypets.utils.SkullUtils;

public class FounderPetSelectMenu implements InventoryProvider {
  private PetType type;
  
  private SmartInventory inventory;
  
  private List<PetBuilder> appliedPets;
  
  public void setType(PetType type) {
    this.type = type;
  }
  
  public void setInventory(SmartInventory inventory) {
    this.inventory = inventory;
  }
  
  public void setAppliedPets(List<PetBuilder> appliedPets) {
    this.appliedPets = appliedPets;
  }
  
  public PetType getType() {
    return this.type;
  }
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public List<PetBuilder> getAppliedPets() {
    return this.appliedPets;
  }
  
  public FounderPetSelectMenu(PetType type) {
    this.type = type;
    this.inventory = SmartInventory.builder().title(StringUtil.color("&7Select Your Pets (" + type.getDisplay() + "&7)")).provider(this).size(5, 9).build();
  }
  
  public void init(Player player, InventoryContents inventoryContents) {
    int row = 0;
    for (PetTier tier : PetTier.values()) {
      if (tier != PetTier.NONE) {
        int iter = 1;
        ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).name(tier.getDisplayName()).durability(tier.getData());
        inventoryContents.set(row * 9, ClickableItem.empty(builder));
        for (InventoryPet pet : PetsPlugin.getInstance().getPetRegistry().getPets().stream().filter(pet -> (pet.getType() == this.type)).filter(pet -> (pet.getPetTier() == tier)).collect(Collectors.toList())) {
          ItemBuilder builder1 = new ItemBuilder(pet.isCanMutate() ? SkullUtils.fromBase64(SkullUtils.Type.ITEM, pet.getSkinIfMutated()) : SkullUtils.fromBase64(SkullUtils.Type.ITEM, pet.getSkinTexture()));
          builder1.name(pet.getPetTier().getColor() + "&l" + pet.getDisplayName() + " Pet");
          builder1.lore("");
          builder1.lore("&7Click me to " + (FounderPetUtils.hasPet(player, pet) ? "&cremove" : "&aadd") + " &7this pet.");
          builder1.lore("");
          inventoryContents.set(row * 9 + iter, ClickableItem.of(builder1, event -> {
                  if (FounderPetUtils.hasPet(player, pet)) {
                    player.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("You have removed the {0}&7 Pet.", pet.getPetTier().getColor() + ChatColor.BOLD.toString() + pet.getDisplayName()));
                    FounderPetUtils.removePet(player, pet);
                  } else {
                    player.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("You have added the {0}&7 Pet.", pet.getPetTier().getColor() + ChatColor.BOLD.toString() + pet.getDisplayName()));
                    FounderPetUtils.storePet(player, pet);
                  } 
                  init(player, inventoryContents);
                }));
          iter++;
        } 
        row++;
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */