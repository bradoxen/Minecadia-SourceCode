package org.infusedpvp.modules.menus;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.modules.struct.HelpType;

public class HelpMenu implements InventoryProvider {
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  private final SmartInventory inventory = SmartInventory.builder()
    .id("help-menu")
    .provider(this)
    .title(StringUtil.color("&8Select a Feature"))
    .size(4, 9)
    .build();
  
  public void init(Player player, InventoryContents contents) {
    PlayerUtils.playSound(player, Sound.BAT_TAKEOFF, 1.25F);
    ItemBuilder PANES = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(DyeColor.GRAY.getData());
    contents.fillBorders(ClickableItem.empty(PANES));
    for (HelpType type : HelpType.values())
      contents.add(ClickableItem.of(type.build(), event -> 
            player.performCommand(type.getCommand()))); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */