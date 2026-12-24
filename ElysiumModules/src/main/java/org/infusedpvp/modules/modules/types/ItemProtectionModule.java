package org.infusedpvp.modules.modules.types;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.commons.cooldown.PlayerCooldownMap;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "ITEM_PROTECTION")
public class ItemProtectionModule extends Module implements Listener {
  private PlayerCooldownMap notifyPickup;
  
  public void onStart() {
    this.notifyPickup = new PlayerCooldownMap("notifyPickup");
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onPlayerPickup(PlayerPickupItemEvent event) {
    boolean isProtected = event.getItem().hasMetadata("protectedItem");
    boolean isTimeTillLoot = event.getItem().hasMetadata("time_till_loot");
    if (!isProtected && !isTimeTillLoot)
      return; 
    Player player = event.getPlayer();
    UUID owner = UUID.fromString(event.getItem().getMetadata(isProtected ? "protectedOwner" : "killers_uuid").get(0).asString());
    long time = System.currentTimeMillis() - event.getItem().getMetadata(isProtected ? "protectedItem" : "time_till_loot").get(0).asLong();
    if (player.getUniqueId().equals(owner))
      return; 
    Profile ownerProfile = ModulesPlugin.getInstance().getProfileManager().getProfile(owner);
    if (ownerProfile != null && 
      ownerProfile.getTrustedLoot().contains(player.getName().toUpperCase()))
      return; 
    if (isTimeTillLoot && time < 15000L) {
      event.setCancelled(true);
      if (this.notifyPickup.isOnCooldown(player, "notifyPickup"))
        return; 
      player.sendMessage(StringUtil.color("&5&l(LOOT) &7These items are currently &fPROTECTED&7!"));
      player.sendMessage(StringUtil.color("&f • &7These items will be available in &f&n" + ((15000L - time) / 1000L) + "&fs."));
      this.notifyPickup.add(player, 10000L);
    } else if (isProtected && (time == -1L || time > System.currentTimeMillis())) {
      event.setCancelled(true);
    } 
  }
  
  @EventHandler
  public void onLightning(EntityDamageEvent event) {
    if (event.getCause() == EntityDamageEvent.DamageCause.LIGHTNING)
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onPlayerDeath(PlayerDeathEvent event) {
    if (event.getEntity().getKiller() == null)
      return; 
    Player victim = event.getEntity();
    Player killer = victim.getKiller();
    if (event.getDrops().isEmpty())
      return; 
    for (ItemStack drops : event.getDrops()) {
      Item item = victim.getWorld().dropItemNaturally(victim.getLocation(), drops);
      item.setMetadata("time_till_loot", new FixedMetadataValue(ModulesPlugin.getInstance(), System.currentTimeMillis()));
      item.setMetadata("killers_uuid", new FixedMetadataValue(ModulesPlugin.getInstance(), killer.getUniqueId()));
    } 
    Bukkit.getScheduler().runTaskLater(ModulesPlugin.getInstance(), () -> {
          killer.sendMessage(StringUtil.color("&5&l(LOOT) &7Your loot will be protected for &f15&f &7Seconds!"));
          killer.sendMessage(StringUtil.color("&f • &7Grant access to other players by typing &f/loot trust <player>&7!"));
        }, 10L);
    event.getDrops().clear();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */