package org.infusedpvp.modules.menus;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.modules.utils.ItemUtil;
import org.infusedpvp.modules.tasks.GiveawayTask;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.content.Pagination;
import org.infusedpvp.commons.utils.inventory.content.SlotIterator;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.struct.GiveawayManager;

public class GiveawayMenu implements InventoryProvider {
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  private final SmartInventory inventory = SmartInventory.builder().title(StringUtil.color("&8Active Giveaways")).size(3, 9).id("giveaway").provider(this).build();
  
  public void init(Player player, InventoryContents inventoryContents) {}
  
  public void update(Player player, InventoryContents contents) {
    int state = contents.<Integer>property("state", 0);
    contents.setProperty("state", state + 1);
    if (state % 20 != 0)
      return; 
    ItemBuilder glass = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(7).name(StringUtil.color(" "));
    contents.fill(ClickableItem.empty(glass));
    ClickableItem[] all = new ClickableItem[GiveawayManager.getInstance().getActiveGiveaways().size()];
    for (int i = 0; i < all.length; i++) {
      GiveawayTask task = GiveawayManager.getInstance().getActiveGiveaways().get(i);
      ItemBuilder item = new ItemBuilder(task.getItem().clone());
      item.lore("");
      item.lore("&5&lGiveaway Info &7(" + TimeUtil.formatSeconds(task.getTime()) + " Left)");
      item.lore(" &5• &fHosted By: " + task.getPersonHosting().getDisplayName());
      item.lore(" &5• &fItem: &d" + ItemUtil.getDisplayName(task.getItem()) + "&7 (x" + task.getItem().getAmount() + ")");
      item.lore(" &5• &fEntries: &d" + task.getPlayers().size());
      item.lore("");
      item.lore(task.getPlayers().contains(player.getUniqueId()) ? "&cYou have already entered the Giveaway!" : "&aClick here to enter the giveaway!");
      all[i] = ClickableItem.of(item, event -> {
            if (event.isLeftClick()) {
              if (task.getPlayers().contains(player.getUniqueId())) {
                player.sendMessage(StringUtil.color(ModulesPlugin.prefix("&cYou are already entered in the giveaway!")));
                player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1.0F, 0.75F);
                return;
              } 
              player.sendMessage(StringUtil.color(ModulesPlugin.prefix("&aYou have entered the giveaway!")));
              task.addPlayer(player);
              player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 0.55F);
              player.closeInventory();
            } 
          });
    } 
    Pagination pagination = contents.pagination();
    pagination.setItems(all);
    pagination.setItemsPerPage(5);
    pagination.addToIterator(contents.newIterator(SlotIterator.Type.HORIZONTAL, 1, 2));
    contents.set(2, 0, ClickableItem.of(new ItemBuilder(Material.ARROW).name("&c&lPrevious &7(Click)").lore("&7Click here to return back to the previous page"), event -> {
            if (pagination.isFirst()) {
              player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1.0F, 0.75F);
              player.sendMessage(StringUtil.color("&cYou have reached the First Page!."));
              return;
            } 
            this.inventory.open(player, pagination.previous().getPage());
          }));
    contents.set(2, 8, ClickableItem.of(new ItemBuilder(Material.ARROW).name("&a&lNext &7(Click)").lore("&7Click here to move forward to the next page"), event -> {
            if (pagination.isLast()) {
              player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1.0F, 0.75F);
              player.sendMessage(StringUtil.color("&cYou have reached the Last Page!."));
              return;
            } 
            this.inventory.open(player, pagination.next().getPage());
          }));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */