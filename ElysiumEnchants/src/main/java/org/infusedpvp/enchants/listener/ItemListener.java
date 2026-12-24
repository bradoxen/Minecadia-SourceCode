package org.infusedpvp.enchants.listener;

import com.infusedpvp.commons.nbt.NBTItem;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.item.misc.HolyWater;
import org.infusedpvp.enchants.item.pouch.EnchantPouch;
import org.infusedpvp.enchants.item.scroll.BlackScroll;
import org.infusedpvp.enchants.item.scroll.WhiteScroll;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class ItemListener implements Listener {

  // Count empty slots in a player's inventory
  public static int getEmptySlots(Player player) {
    int empty = 0;
    for (ItemStack itemStack : player.getInventory().getContents()) {
      if (itemStack == null || itemStack.getType() == Material.AIR) empty++;
    }
    return empty;
  }

  // Handle inventory clicks for applying items
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onClickItem(InventoryClickEvent event) {
    ItemStack cursor = event.getCursor();
    if (cursor == null || !cursor.hasItemMeta() || !cursor.getItemMeta().hasDisplayName()) return;

    ItemStack clicked = event.getCurrentItem();
    if (clicked == null || !MaterialUtil.isEquipment(clicked)) return;

    String itemName = new NBTItem(cursor).getString("applicableItem");
    if (itemName == null) return;

    ApplicableItem applicableItem = ItemManager.get(itemName);
    if (applicableItem == null) return;

    if (!(event.getWhoClicked() instanceof Player)) return;
    Player player = (Player) event.getWhoClicked();

    if (!(event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory)) {
      player.sendMessage(Enchants.prefix("&cYou can only use a {0} &cin your own inventory.",
              cursor.getItemMeta().getDisplayName()));
      return;
    }

    if (!applicableItem.overridesApplication() && !applicableItem.canApply(player, clicked, cursor)) return;

    applicableItem.applyToItem(player, clicked, cursor, event);
  }

  // Handle right-click interactions with scrolls and holy water
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT")) return;

    Player player = event.getPlayer();
    if (player == null) return;

    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || !itemStack.hasItemMeta()) return;

    if (!itemStack.getItemMeta().hasDisplayName() || !itemStack.getItemMeta().hasLore()) return;

    boolean cancel = false;

    if (WhiteScroll.get().isItem(itemStack) || HolyWater.get().isItem(itemStack)) {
      cancel = true;
      player.setItemInHand(itemStack.clone());
      player.updateInventory();
    } else if (BlackScroll.get().isItem(itemStack)) {
      cancel = true;
    }

    if (cancel) event.setCancelled(true);
  }

  // Handle right-clicking enchant pouches
  @EventHandler(priority = EventPriority.LOW)
  public void onClickPouch(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT")) return;

    Player player = event.getPlayer();
    if (player == null) return;

    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || !EnchantPouch.isEnchantPouch(itemStack)) return;

    if (getEmptySlots(player) <= 3) {
      player.sendMessage(Enchants.prefix("&cYou must have more than 3 empty slots to use this item."));
      return;
    }

    event.setCancelled(true);

    // Decrease pouch count or remove it
    if (itemStack.getAmount() > 1) {
      itemStack.setAmount(itemStack.getAmount() - 1);
      player.setItemInHand(itemStack);
    } else {
      player.setItemInHand(null);
    }

    // Give loot from the pouch
    EnchantPouch.getPouchLoot(EnchantPouch.getRarity(itemStack))
            .forEach(item -> player.getInventory().addItem(item));

    player.updateInventory();
    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
    player.playEffect(EntityEffect.VILLAGER_HAPPY);
  }
}
