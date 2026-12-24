package org.infusedpvp.lootbags.menus;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.LootBag;

public class LootBagDisplayMenu implements InventoryProvider {
  private static final ItemStack NONE = new ItemBuilder(Material.BARRIER).name("&c&l???").lore("&7Check back later, there are no active loot boxes.");
  
  private static final SmartInventory inventory = SmartInventory.builder().title("Lootbag").size(3, 9).provider(new LootBagDisplayMenu()).build();
  
  public static SmartInventory getInventory() {
    return inventory;
  }
  
  public void init(Player player, InventoryContents contents) {
    contents.fill(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(7)));
    LootBag lootBag = LootBagPlugin.getInstance().getManager().findShowcasedLootBag();
    contents.set(1, 4, ClickableItem.of((lootBag == null) ? NONE : lootBag.getItemStack(), event -> {
            player.sendMessage(StringUtil.color("&c&l(!) &CThis item is locked!"));
            player.sendMessage(StringUtil.color("&7Purchase this item at &nstore.infusedpvp.org&7!"));
            PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
            player.closeInventory();
          }));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */