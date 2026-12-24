package org.infusedpvp.lootbags.menus.hype;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.menus.LootBagPreviewMenu;
import org.infusedpvp.lootbags.struct.CrateType;
import org.infusedpvp.lootbags.struct.LootBag;

public class HypeBoxListMenu implements InventoryProvider {
  private static final SmartInventory inventory = SmartInventory.builder().id("hype-box-menu").provider(new HypeBoxListMenu()).size(6, 9).title(StringUtil.color("&8Hype Boxes")).build();
  
  public static SmartInventory getInventory() {
    return inventory;
  }
  
  public void init(Player player, InventoryContents contents) {}
  
  public void update(Player player, InventoryContents contents) {
    int state = contents.<Integer>property("state", 0);
    contents.setProperty("state", state + 1);
    if (state % 11 != 0)
      return; 
    contents.fillBorders(ClickableItem.empty(HypeBox.getSIDES().clone()));
    int i = 10;
    for (LootBag hype : LootBagPlugin.getInstance().getManager().getLootBags()) {
      if (hype.getType() != CrateType.HYPE_BOX)
        continue; 
      contents.set(i, ClickableItem.of(hype.getLootBag(), event -> {
              if (player.hasPermission("infused.admin")) {
                player.getInventory().addItem(hype.getLootBag());
                PlayerUtils.playSound(player, Sound.CHICKEN_EGG_POP, 1.0F);
              } else {
                new LootBagPreviewMenu(hype).show(player);
              } 
            }));
      i++;
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */