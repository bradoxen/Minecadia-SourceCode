package org.infusedpvp.kits.menu;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.kits.struct.KitType;

public class KitTypeUI {
  private final ChestMenu menu = new ChestMenu("All Available Kits", 3);
  
  public void show(Player player) {
    this.menu.fillSides(Button.PLACEHOLDER);
    this.menu.setButton(11, new Button(new ItemBuilder(Material.CHEST).name("&5&lRank Kits").lore("&7Click here to view", "&7all of the &5Rank&7 kits."), (player1, clickInformation) -> new KitListUI(KitType.NORMAL).show(player1)));
    this.menu.setButton(13, new Button(new ItemBuilder(Material.ENDER_CHEST).name("&d&lGKits").lore("&7Click here to view", "&7all of the &DGKits&7."), (player1, clickInformation) -> new KitListUI(KitType.GKIT).show(player1)));
    this.menu.setButton(15, new Button(new ItemBuilder(Material.ENDER_CHEST).name("&b&lVKits").lore("&7Click here to view", "&7all of the &bVKits&7."), (player1, clickInformation) -> new KitListUI(KitType.VKIT).show(player1)));
    this.menu.buildInventory();
    this.menu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */