package org.infusedpvp.lootbags.listeners;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.menus.LootBagPreviewMenu;
import org.infusedpvp.lootbags.struct.CrateType;
import org.infusedpvp.lootbags.struct.HalfType;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootbags.utils.LootBagUtils;
import org.infusedpvp.modules.utils.FlightUtils;

public class LootBagListener implements Listener {
  private final LootBagPlugin plugin;
  
  public LootBagListener(LootBagPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    LootBagPlugin.getInstance().getAnimationManager().getAnimationHashMap().remove(event.getPlayer().getUniqueId());
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onInteract(PlayerInteractEvent event) {
    if (event.getAction().equals(Action.PHYSICAL))
      return; 
    Player player = event.getPlayer();
    ItemStack hand = player.getItemInHand();
    if (!LootBagUtils.isLootBag(hand))
      return; 
    LootBag lootBag = LootBagUtils.getLootBag(hand);
    if (lootBag == null)
      return; 
    event.setCancelled(true);
    if (this.plugin.getHypeManager().getOpeningHypeBoxes().contains(player.getUniqueId())) {
      player.sendMessage(LootBagPlugin.hypePrefix("You cannot open a hype box while your rolling one!"));
      return;
    } 
    if (event.getAction().name().contains("LEFT")) {
      if (lootBag.getType() != CrateType.MONTHLY)
        new LootBagPreviewMenu(lootBag).show(player); 
      return;
    } 
    if (!FlightUtils.isInWhitelistedWorld(player)) {
      player.sendMessage(LootBagPlugin.prefix("&cYou can only open loot bags in the over world."));
      return;
    } 
    if (lootBag.getRewards().isEmpty()) {
      player.sendMessage(LootBagPlugin.prefix("&cThis lootbag has no rewards."));
      return;
    } 
    if (player.getInventory().firstEmpty() == -1) {
      player.sendMessage(LootBagPlugin.prefix("&cPlease clear a slot to open this lootbag."));
      return;
    } 
    double chance = 0.0D;
    if (player.hasPermission("group.infused"))
      chance += 7.5D; 
    if (player.hasPermission("group.galactic"))
      chance += 5.0D; 
    if (lootBag.getType() == CrateType.LOOTBAG && RandomUtil.getChance(chance)) {
      PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F);
      player.sendMessage(LootBagPlugin.prefix("&7You have kept your &fLoot Bag&7 because of your &aRank&7 buff!"));
      lootBag.executeLootBag(player, false);
      return;
    } 
    lootBag.executeLootBag(player, true);
  }
  
  @EventHandler
  public void onApply(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    if (event.getClickedInventory() != player.getInventory())
      return; 
    ItemStack cursor = event.getCursor();
    ItemStack clicked = event.getCurrentItem();
    if (!event.isLeftClick())
      return; 
    if (!LootBagUtils.isHalf(clicked))
      return; 
    if (!LootBagUtils.isHalf(cursor))
      return; 
    HalfType cursorHalf = LootBagUtils.getHalfType(cursor);
    HalfType clickedHalf = LootBagUtils.getHalfType(clicked);
    event.setCancelled(true);
    if (cursor.getAmount() > 1 || clicked.getAmount() > 1) {
      player.sendMessage(LootBagPlugin.prefix("&cYou can only apply 1 shard at a time"));
      PlayerUtils.playSound(player, Sound.ITEM_BREAK, 1.25F);
      return;
    } 
    if (LootBagUtils.getHalfLootBox(cursor) != LootBagUtils.getHalfLootBox(clicked)) {
      player.sendMessage(LootBagPlugin.prefix("&cYou must have the same lootbag shards to merge them!"));
      PlayerUtils.playSound(player, Sound.ITEM_BREAK, 1.25F);
      return;
    } 
    if (clickedHalf == cursorHalf) {
      player.sendMessage(LootBagPlugin.prefix("&cYou must have 2 different shards inorder to merge them!"));
      PlayerUtils.playSound(player, Sound.ITEM_BREAK, 1.25F);
      return;
    } 
    LootBag lootBag = LootBagUtils.getHalfLootBox(clicked);
    if (lootBag != null) {
      event.setCursor(lootBag.getLootBag());
      event.setCurrentItem(null);
      PlayerUtils.playSound(player, Sound.HORSE_ARMOR, 2.5F);
      player.sendMessage(LootBagPlugin.prefix("You have &asuccessfully &7merged two shards into a {0}&7!", lootBag.getDisplayName()));
    } 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onEntityInteract(PlayerInteractAtEntityEvent event) {
    if (event.getRightClicked() instanceof org.bukkit.entity.ArmorStand)
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onEntityInteract(PlayerInteractEntityEvent event) {
    if (event.getRightClicked() instanceof org.bukkit.entity.ArmorStand)
      event.setCancelled(true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */