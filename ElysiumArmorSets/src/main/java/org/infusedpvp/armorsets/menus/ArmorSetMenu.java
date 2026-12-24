package org.infusedpvp.armorsets.menus;

import java.util.List;
import java.util.stream.Collectors;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;

public class ArmorSetMenu implements InventoryProvider {
  private static final List<ArmorSet> sets = ArmorSetPlugin.getInstance().getArmorSetRegistry().getRegisteredSets().stream().filter(set -> !ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(set)).collect(Collectors.toList());

    @Getter
    private static final SmartInventory inventory = SmartInventory.builder()
    .size(calculateTotalRows(), 9)
    .title(StringUtil.color("&8All Armor Sets"))
    .provider(new ArmorSetMenu())
    .build();
  
  private static int calculateTotalRows() {
    return 3;
  }
  
  public void init(Player player, InventoryContents contents) {
    for (ArmorSet set : sets) {
      ItemBuilder builder = new ItemBuilder(set.getDisplayMaterial())
        .name("&n" + set.getDisplayName())
        .lore(set.buildArmor(ArmorPiece.HELMET).getItemMeta().getLore())
        .lore("&7Click me to view this armor set.");
      contents.add(ClickableItem.of(builder, event -> {
              if (event.isLeftClick() || event.isRightClick()) {
                ChestMenu setMenu = new ChestMenu(set.getDisplayName() + " Set", 3);
                setMenu.fillSides(Button.PLACEHOLDER);
                for (ArmorPiece piece : ArmorPiece.values()) {
                  ItemStack i = set.buildArmor(piece);
                  if (i != null)
                    setMenu.addButton(new Button(i)); 
                } 
                setMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW)
                      .name("&c&lGo Back")
                      .lore("&7Click here to return"), (player2, clickInformation) -> 
                      
                      inventory.open(player2)));
                setMenu.buildInventory();
                setMenu.show(player);
              } 
            }));
    } 
    contents.set(26, ClickableItem.of(new ItemBuilder(Material.OBSIDIAN).name("&e&lExpedition Sets").lore("&7Click to view expedition sets."), event -> {
            ChestMenu menu = new ChestMenu("All Expedition Sets", 1);
            for (ArmorSet set : ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet()) {
              menu.addButton(new Button(new ItemBuilder(set.getDisplayMaterial()).name("&n" + set.getDisplayName()).lore(set.buildArmor(ArmorPiece.HELMET).getItemMeta().getLore()).lore("&7Click me to view this armor set."), (player1, clickInformation) -> {
                      ChestMenu setMenu = new ChestMenu(set.getDisplayName() + " Set", 3);
                      setMenu.fillSides(Button.PLACEHOLDER);
                      for (ArmorPiece piece : ArmorPiece.values()) {
                        ItemStack i = set.buildArmor(piece);
                        if (i != null)
                          setMenu.addButton(new Button(i)); 
                      } 
                      setMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW)
                            .name("&c&lGo Back")
                            .lore("&7Click here to return"), (player2, clickInformation1) -> 
                            
                            menu.show(player2)));
                      setMenu.buildInventory();
                      setMenu.show(player);
                    }));
            } 
            menu.buildInventory();
            menu.show(player);
          }));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */