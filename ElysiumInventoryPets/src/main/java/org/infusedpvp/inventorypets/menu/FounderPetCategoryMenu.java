package org.infusedpvp.inventorypets.menu;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.FounderPetUtils;

public class FounderPetCategoryMenu implements InventoryProvider {
  public void setInventory(SmartInventory inventory) {
    this.inventory = inventory;
  }
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  private SmartInventory inventory = SmartInventory.builder().provider(this).title("Founder Pet (Choose a Category)").size(1, 9).build();
  
  public void init(Player player, InventoryContents contents) {
    contents.set(2, ClickableItem.of(new ItemBuilder(Material.STAINED_GLASS_PANE).name("&e&lPassive Pets").lore("&7Click to select your passive pets.").durability(DyeColor.YELLOW.getWoolData()), event ->
          new FounderPetSelectMenu(PetType.PASSIVE).getInventory().open(player)));
    ItemBuilder list = new ItemBuilder(Material.REDSTONE_TORCH_ON).name("&c&lCurrent Selected Pets");
    for (InventoryPet pet : FounderPetUtils.getAllPets(player))
      list.lore("&f • " + pet.getPetTier().getColor() + "&l" + pet.getDisplayName()); 
    contents.set(4, ClickableItem.empty(list));
    contents.set(6, ClickableItem.of(new ItemBuilder(Material.STAINED_GLASS_PANE).name("&a&lActive Pets").lore("&7Click to select your active pets.").durability(DyeColor.GREEN.getWoolData()), event ->
          new FounderPetSelectMenu(PetType.ACTIVE).getInventory().open(player)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */