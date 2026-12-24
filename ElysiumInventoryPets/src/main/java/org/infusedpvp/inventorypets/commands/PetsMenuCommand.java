package org.infusedpvp.inventorypets.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.utils.SkullUtils;

@CommandAlias("pets")
public class PetsMenuCommand extends BaseCommand {
  private ChestMenu menu;
  
  @Default
  public void onPets(Player player) {
    if (this.menu == null)
      buildMenu(); 
    this.menu.show(player);
  }
  
  private void buildMenu() {
    this.menu = new ChestMenu("&7Select a Tier", 1);
    for (PetTier tier : PetTier.values()) {
      this.menu.setButton(tier.getSlot(), new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(tier.getData()).name(tier.getColor() + tier.getDisplayName() + " Pets").lore("", "&fClick me to view all of the", tier.getColor() + tier.getDisplayName() + "&f pets.", ""), (player, clickInformation) -> {
              List<InventoryPet> pets = PetsPlugin.getInstance().getPetRegistry().getPets().stream().filter(inventoryPet -> (inventoryPet.getPetTier() == tier)).collect(Collectors.toList());
              ChestMenu previewing = new ChestMenu(tier.getColor() + tier.getDisplayName() + " &7Pets (" + pets.size() + ")", 1);
              for (InventoryPet pet : pets) {
                ItemBuilder builder = new ItemBuilder(SkullUtils.fromBase64(SkullUtils.Type.ITEM, pet.getSkinTexture()));
                builder.name(pet.getPetTier().getColor() + "&l" + pet.getDisplayName() + " Pet");
                builder.lore(pet.getPetTier().getColor() + pet.getPetTier().getDisplayName() + " Pet");
                builder.lore("");
                builder.lore(pet.getType().getDisplay());
                for (String s : StringUtil.formatLore(pet.getDescription()))
                  builder.lore(ChatColor.WHITE + ChatColor.stripColor(s)); 
                builder.lore("");
                if (pet.getCooldownString() != null) {
                  builder.lore("&fCooldown:");
                  builder.lore("  " + ChatColor.WHITE + ChatColor.stripColor(pet.getCooldownString()));
                  builder.lore("");
                } 
                if (pet.getBuffDisplay() != null && !pet.getBuffDisplay().isEmpty()) {
                  builder.lore("&fBuffs:");
                  for (String s : pet.getBuffDisplay())
                    builder.lore("  " + s); 
                } 
                if (pet.getMutatedBuffDisplay() != null && !pet.getMutatedBuffDisplay().isEmpty()) {
                  builder.lore("");
                  builder.lore("&e&lS&6&lh&e&li&6&ln&e&ly&6&l &6&lB&e&lu&6&lf&e&lf&6&ls&e&l:");
                  for (String s : pet.getMutatedBuffDisplay())
                    builder.lore("  " + s); 
                } 
                previewing.addButton(builder);
              } 
              previewing.setButton(8, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different tier."), (player1, clickInformation1) -> this.menu.show(player1)));
              previewing.buildInventory();
              previewing.show(player);
            }));
    } 
    this.menu.buildInventory();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */