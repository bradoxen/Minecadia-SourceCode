package org.infusedpvp.enchants.enchant.weapons.bows;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "When an ally or faction member is hit with your arrow, you teleport to them.")
public class TeleportationEnchant extends InfusedEnchant implements Listener {
  public TeleportationEnchant() {
    super("Teleportation", MaterialList.BOW);
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!event.isCancelled())
      return; 
    if (!(event.getDamager() instanceof Arrow) || !(event.getEntity() instanceof Player))
      return; 
    Arrow arrow = (Arrow)event.getDamager();
    if (!(arrow.getShooter() instanceof Player))
      return; 
    event.getDamager().remove();
    Player player = (Player)arrow.getShooter();
    Player other = (Player)event.getEntity();
    if (!player.getWorld().getName().toUpperCase().contains("VOYAGE") && !other.getWorld().getName().toUpperCase().contains("VOYAGE") && 
      !FactionUtil.isAlly(player, other))
      return; 
    ItemStack itemStack = player.getItemInHand();
    int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(this, -1);
    if (level <= 0)
      return; 
    double distance = arrow.getLocation().distance(player.getLocation());
    if (distance >= 50.0D) {
      player.sendMessage(Enchants.prefix("Your arrow must be within a range of 50 meters or less from the other player to cause proc."));
      return;
    } 
    event.setCancelled(true);
    Location location = other.getLocation().clone();
    location.setPitch(player.getLocation().getPitch());
    location.setYaw(player.getLocation().getYaw());
    event.getDamager().remove();
    PlayerUtils.playSound(player, Sound.ENDERMAN_TELEPORT, 1.25F);
    player.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */