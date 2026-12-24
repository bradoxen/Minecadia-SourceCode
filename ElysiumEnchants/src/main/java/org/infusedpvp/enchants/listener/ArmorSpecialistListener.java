package org.infusedpvp.enchants.listener;

import com.google.common.collect.Lists;
import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.scroll.MysteryRuneScroll;
import org.infusedpvp.enchants.menu.ArmorSpecialMenu;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class ArmorSpecialistListener implements Listener {
  private static final Map<UUID, List<ItemStack>> storedItems = new HashMap<>();
  
  private Enchants enchants;
  
  public ArmorSpecialistListener(Enchants enchants) {
    this.enchants = enchants;
  }
  
  @EventHandler
  public void onCLikc(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (!MysteryRuneScroll.isItem(item))
      return; 
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    if (item.getAmount() > 1) {
      item.setAmount(item.getAmount() - 1);
    } else {
      player.setItemInHand(null);
    } 
    PlayerUtils.giveOrDropProtectedItem(player, MysteryRuneScroll.getBook(player, item), -1);
    PlayerUtils.playSound(player, Sound.FIREWORK_BLAST, 0.75F);
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onClick(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    if (!player.hasMetadata("armorStuff"))
      return; 
    if (event.getClickedInventory() != null && event.getClickedInventory().getType() == InventoryType.PLAYER) {
      event.setCancelled(true);
      ItemStack item = event.getCurrentItem();
      if (item == null || item.getType() == Material.AIR)
        return; 
      if (MaterialUtil.isEquipment(item)) {
        if (EnchantmentAPI.getEnchantments(item).isEmpty()) {
          player.sendMessage(Enchants.prefix("This item does not have any valid enchants."));
          PlayerUtils.playSound(player, Sound.VILLAGER_NO, 1.25F);
          return;
        } 
        if (storedItems.containsKey(player.getUniqueId()) && storedItems.get(player.getUniqueId()).size() + 1 >= 12) {
          player.sendMessage(Enchants.prefix("Max Slots."));
          PlayerUtils.playSound(player, Sound.VILLAGER_NO, 1.25F);
          return;
        } 
        event.setCurrentItem(null);
        createOrAdd(player, item);
      } 
    } 
  }
  
  public void createOrAdd(Player player, ItemStack item) {
    if (storedItems.containsKey(player.getUniqueId())) {
      storedItems.get(player.getUniqueId()).add(item);
    } else {
      storedItems.put(player.getUniqueId(), Lists.newArrayList(item));
    } 
    Optional<SmartInventory> inventory = CommonsPlugin.getInstance().getInventoryManager().getInventory(player);
    Optional<InventoryContents> contents = CommonsPlugin.getInstance().getInventoryManager().getContents(player);
    if (contents.isPresent() && inventory.isPresent() && inventory.get().getProvider() instanceof ArmorSpecialMenu) {
      ArmorSpecialMenu menu = (ArmorSpecialMenu)inventory.get().getProvider();
      menu.init(player, contents.get());
    } 
    PlayerUtils.playSound(player, Sound.NOTE_PLING, 1.25F);
  }
  
  public void remove(Player player, ItemStack itemStack) {
    if (storedItems.containsKey(player.getUniqueId()))
      storedItems.get(player.getUniqueId()).remove(itemStack); 
  }
  
  public boolean isEmpty(Player player) {
    return (!storedItems.containsKey(player.getUniqueId()) || storedItems.get(player.getUniqueId()).isEmpty());
  }
  
  public Enchants getEnchants() {
    return this.enchants;
  }
  
  public static Map<UUID, List<ItemStack>> getStoredItems() {
    return storedItems;
  }
  
  public void setEnchants(Enchants enchants) {
    this.enchants = enchants;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */