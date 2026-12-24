package org.infusedpvp.lootbags.menus;

import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.CrateType;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootmanager.utils.RetroUtils;

public class LootbagListMenu {
  private final CrateType toShow;
  
  public LootbagListMenu(CrateType bags) {
    this.toShow = bags;
  }
  
  public void show(Player player) {
    PaginatedMenu menu = new PaginatedMenu("All Available Lootbags", 6, 28);
    menu.fillSides(Button.PLACEHOLDER);
    List<LootBag> bags = LootBagPlugin.getInstance().getManager().getLootBags().stream().filter(lb -> (lb.getType() == this.toShow)).collect(Collectors.toList());
    for (LootBag bag : bags) {
      ItemBuilder builder = new ItemBuilder(bag.getLootBag());
      builder.lore("");
      builder.lore("&f • Internal Name: " + bag.getInternalName());
      builder.lore("&f • Bag Type: " + RetroUtils.capitalize(bag.getType().name().toLowerCase().replace('_', ' ')));
      builder.lore("");
      builder.lore("&7Left Click to receive Lootbag.");
      builder.lore("&7Right Click to edit Lootbag.");
      menu.addButton(new Button(builder, (player1, clickInformation) -> {
              if (clickInformation.getClickType().isLeftClick()) {
                player1.getInventory().addItem(bag.getLootBag());
              } else {
                new LootBagCreationMenu(bag).show(player1);
              } 
            }));
    } 
    menu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a new category."), (player1, clickInformation) -> new LootbagCategoryMenu().show(player1)));
    menu.buildInventory();
    menu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */