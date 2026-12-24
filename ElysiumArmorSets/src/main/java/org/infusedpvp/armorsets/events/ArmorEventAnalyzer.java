package org.infusedpvp.armorsets.events;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.armorsets.ArmorSetPlugin;

public class ArmorEventAnalyzer implements Listener {
  private final Map<UUID, ItemStack[]> contents = Maps.newConcurrentMap();
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onEvent(InventoryClickEvent event) {
    Inventory inventory = event.getClickedInventory();
    if (event.getWhoClicked() instanceof Player && inventory != null && (inventory.getType() == InventoryType.CRAFTING || inventory.getType() == InventoryType.PLAYER) && (ArmorType.matchType(event.getCurrentItem()) != null || ArmorType.matchType(event.getCursor()) != null))
      check((Player)event.getWhoClicked()); 
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onEvent(PlayerInteractEvent event) {
    if (event.getItem() == null)
      return; 
    String name = event.getItem().getType().toString();
    if (event.getAction().toString().contains("RIGHT") && (name.contains("_HELMET") || name.contains("_CHESTPLATE") || 
      name.contains("_LEGGINGS") || name.contains("_BOOTS")))
      check(event.getPlayer()); 
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onEvent(PlayerItemBreakEvent event) {
    check(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onEvent(PlayerDeathEvent event) {
    check(event.getEntity());
  }
  
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onEvent(PlayerRespawnEvent event) {
    check(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onEvent(PlayerJoinEvent event) {
    check(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onEvent(PlayerChangedWorldEvent event) {
    check(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onEvent(PlayerQuitEvent event) {
    this.contents.remove(event.getPlayer().getUniqueId());
    Arrays.stream(event.getPlayer().getEquipment().getArmorContents())
      .filter(Objects::nonNull)
      .forEach(armorPiece -> Bukkit.getPluginManager().callEvent(new PlayerArmorUnEquipEvent(event.getPlayer(), armorPiece)));
  }
  
  public void check(final Player player) {
    new BukkitRunnable() {
        public void run() {
          ItemStack[] saved = ArmorEventAnalyzer.this.contents.get(player.getUniqueId());
          ItemStack[] now = player.getEquipment().getArmorContents();
          for (int i = 0; i < now.length; i++) {
            if (now[i] == null && saved != null && saved[i] != null) {
              Bukkit.getPluginManager().callEvent(new PlayerArmorUnEquipEvent(player, saved[i]));
            } else if (now[i] != null && (saved == null || saved[i] == null)) {
              Bukkit.getPluginManager().callEvent(new PlayerArmorEquipEvent(player, now[i]));
            } else if (saved != null && !now[i].toString().equalsIgnoreCase(saved[i].toString())) {
              Bukkit.getPluginManager().callEvent(new PlayerArmorUnEquipEvent(player, saved[i]));
              Bukkit.getPluginManager().callEvent(new PlayerArmorEquipEvent(player, now[i]));
            } 
          } 
          ArmorEventAnalyzer.this.contents.put(player.getUniqueId(), now);
        }
      }.runTaskLater(ArmorSetPlugin.getInstance(), 1L);
  }
  
  public ArmorEventAnalyzer() {
    for (Player p : Bukkit.getOnlinePlayers())
      this.contents.putIfAbsent(p.getUniqueId(), p.getEquipment().getArmorContents()); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */