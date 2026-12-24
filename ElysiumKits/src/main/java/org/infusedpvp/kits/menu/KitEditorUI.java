package org.infusedpvp.kits.menu;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.content.Pagination;
import org.infusedpvp.commons.utils.inventory.content.SlotIterator;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitReward;
import org.infusedpvp.kits.util.RewardUtils;

public class KitEditorUI implements InventoryProvider, Listener {
  public static final HashMap<UUID, KitReward> typing = new HashMap<>();
  
  private final KitData kitData;
  
  private final List<String> validActions = Arrays.asList("setchance", "setminamount", "setmaxamount", "setcost");
  
  private final SmartInventory inv;
  
  public KitEditorUI(KitData data) {
    this.kitData = data;
    this.inv = SmartInventory.builder().provider(this).id("Kit-Editor-UI").title(StringUtil.color("Editing Kit Loot: " + this.kitData.getDisplayName())).size(5, 9).clickable(true).build();
    Bukkit.getPluginManager().registerEvents(this, KitsPlugin.getInstance());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
  public void onClick(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    if (!event.getInventory().getTitle().equals(getInv().getTitle()))
      return; 
    ItemStack item = event.getCurrentItem();
    if (item == null || item.getType() == Material.AIR)
      return; 
    if (event.getClickedInventory() == event.getInventory())
      return; 
    if (!event.isLeftClick())
      return; 
    event.setCancelled(true);
    player.sendMessage(KitsPlugin.prefix("You have added a new item called {0}&7.", item.getItemMeta().getDisplayName()));
    KitReward kitReward = new KitReward(item);
    this.kitData.getInventory().add(kitReward);
    sound(player);
    this.inv.open(player);
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onChat(AsyncPlayerChatEvent event) {
    Player player = event.getPlayer();
    if (!typing.containsKey(player.getUniqueId()))
      return; 
    event.setCancelled(true);
    String message = event.getMessage();
    String checker = message.split(" ")[0];
    String argument = message.split(" ")[1];
    if (!this.validActions.contains(checker)) {
      player.sendMessage(KitsPlugin.prefix("&cThis is not a valid action."));
      player.sendMessage(KitsPlugin.prefix("Valid Actions: " + this.validActions));
      typing.remove(player.getUniqueId());
      return;
    } 
    Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
          if (message.contains("setchance"))
            try {
              double chance = Double.parseDouble(argument);
              KitReward reward2 = typing.get(player.getUniqueId());
              reward2.setChance(chance);
              typing.remove(player.getUniqueId());
              this.inv.open(player);
              player.sendMessage(KitsPlugin.prefix("Your current loot action has been completed."));
              sound(player);
            } catch (Exception e) {
              player.sendMessage(KitsPlugin.prefix("&cInvalid chance."));
              typing.remove(player.getUniqueId());
              return;
            }  
          if (message.contains("setmaxamount"))
            try {
              int amount = Integer.parseInt(argument);
              KitReward reward = typing.get(player.getUniqueId());
              reward.setMax(amount);
              typing.remove(player.getUniqueId());
              this.inv.open(player);
              player.sendMessage(KitsPlugin.prefix("Your current loot action has been completed."));
              sound(player);
            } catch (Exception e) {
              player.sendMessage(KitsPlugin.prefix("&cInvalid amount."));
              typing.remove(player.getUniqueId());
              return;
            }  
          if (message.contains("setminamount"))
            try {
              int amount = Integer.parseInt(argument);
              KitReward reward = typing.get(player.getUniqueId());
              reward.setMin(amount);
              typing.remove(player.getUniqueId());
              this.inv.open(player);
              player.sendMessage(KitsPlugin.prefix("Your current loot action has been completed."));
              sound(player);
            } catch (Exception e) {
              player.sendMessage(KitsPlugin.prefix("&cInvalid amount."));
              typing.remove(player.getUniqueId());
              return;
            }  
          if (message.contains("setcost"))
            try {
              int amount = Integer.parseInt(argument);
              KitReward reward = typing.get(player.getUniqueId());
              reward.setCost(amount);
              typing.remove(player.getUniqueId());
              this.inv.open(player);
              player.sendMessage(KitsPlugin.prefix("Your current loot action has been completed."));
              sound(player);
            } catch (Exception e) {
              player.sendMessage(KitsPlugin.prefix("&cInvalid amount."));
              typing.remove(player.getUniqueId());
            }  
        }, 2L);
  }
  
  private void sound(Player player) {
    PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F);
  }
  
  public void init(Player player, InventoryContents inventoryContents) {
    inventoryContents.fillBorders(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.GRAY.getWoolData())));
    Pagination pagination = inventoryContents.pagination();
    List<KitReward> toAdd = this.kitData.getInventory();
    ClickableItem[] all = new ClickableItem[toAdd.size()];
    for (int i = 0; i < all.length; i++) {
      KitReward reward = toAdd.get(i);
      ItemBuilder builder = new ItemBuilder(reward.getItemStack().clone());
      builder.lore("");
      builder.lore("&a&lRelative Chance");
      double abs = (RewardUtils.getPercentageCount(this.kitData.getInventory()) != 0.0D) ? (reward.getChance() / RewardUtils.getPercentageCount(this.kitData.getInventory())) : 0.0D;
      builder.lore("&a" + reward.getChance() + "%");
      builder.lore("");
      builder.lore("&e&lAbsolute Chance");
      builder.lore("&e" + (abs * 100.0D) + "%");
      builder.lore("");
      builder.lore("&c&lMinimum Amount");
      builder.lore("&c" + reward.getMin());
      builder.lore("");
      builder.lore("&6&lMaximum Amount");
      builder.lore("&6" + reward.getMax());
      builder.lore("");
      builder.lore("&e&lCost Amount");
      builder.lore("&e" + reward.getCost());
      builder.lore("");
      builder.lore("&7Click to edit this reward.");
      all[i] = ClickableItem.of(builder, event -> {
            event.setCancelled(true);
            if (event.getClick().isShiftClick() && event.getClick().isLeftClick()) {
              KitLootDeletionUI menu = new KitLootDeletionUI(this.kitData, reward);
              menu.init(player);
              return;
            } 
            if (event.getClick().isLeftClick() && !event.getClick().isShiftClick()) {
              player.getInventory().addItem(reward.getItemStack());
              return;
            } 
            if (event.getClick().isRightClick() && !event.getClick().isShiftClick()) {
              typing.put(player.getUniqueId(), reward);
              player.closeInventory();
              player.sendMessage(KitsPlugin.prefix("Type a new action for this reward."));
              player.sendMessage(KitsPlugin.prefix("Valid Actions: setchance (chance) | setminamount (amount) | setmaxamount (amount) | setcost (cost)"));
            } 
            if (event.getClick().isRightClick() && event.getClick().isShiftClick()) {
              player.closeInventory();
              new KitRewardOptionsUI(this.kitData, reward).getInv().open(player);
            } 
          });
    } 
    pagination.setItems(all);
    pagination.setItemsPerPage(27);
    pagination.addToIterator(inventoryContents.newIterator(SlotIterator.Type.HORIZONTAL, 1, 0));
    inventoryContents.set(4, 3, ClickableItem.of(new ItemBuilder(Material.ARROW).name("&4&l[&c&l!&4&l] &cPrevious Page &7(Click)"), event -> {
            if (pagination.isFirst()) {
              player.sendMessage(StringUtil.color("&c&l(!) &cFirst Page."));
              return;
            } 
            this.inv.open(player, pagination.previous().getPage());
          }));
    inventoryContents.set(4, 5, ClickableItem.of(new ItemBuilder(Material.ARROW).name("&2&l[&a&l!&2&l] &aNext Page &7(Click)"), event -> {
            if (pagination.isLast()) {
              player.sendMessage(StringUtil.color("&c&l(!) &cLast Page."));
              return;
            } 
            this.inv.open(player, pagination.next().getPage());
          }));
  }
  
  public KitData getKitData() {
    return this.kitData;
  }
  
  public SmartInventory getInv() {
    return this.inv;
  }
  
  public List<String> getValidActions() {
    return this.validActions;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */