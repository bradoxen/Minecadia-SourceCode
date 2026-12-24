package org.infusedpvp.inventorypets.listeners;

import java.util.Collections;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.PetHolster;
import org.infusedpvp.inventorypets.menu.PetHolsterMenu;
import org.infusedpvp.inventorypets.struct.PetBuilder;

public class PetHolsterListener implements Listener {
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onPlace(BlockPlaceEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!PetHolster.isPetHolster(itemStack))
      return; 
    event.setCancelled(true);
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onInteract(PlayerInteractEvent event) {
    ItemStack itemStack = event.getItem();
    if (!PetHolster.isPetHolster(itemStack))
      return; 
    List<PetBuilder> builders = PetHolster.getPets(event.getItem());
    Action action = event.getAction();
    Player player = event.getPlayer();
    if (player.isSneaking() && action.name().contains("RIGHT")) {
      PetHolsterMenu menu = new PetHolsterMenu(PetsPlugin.getInstance(), (builders != null) ? builders : Collections.emptyList());
      menu.getInventory().open(player);
      return;
    } 
    if (!LocUtil.canPvp(player, player.getLocation())) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou cannot use pets in non-PvP regions."));
      return;
    } 
    if (builders == null || builders.isEmpty()) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYour Pet Holster is empty."));
      return;
    } 
    if (player.getWorld().getName().toLowerCase().contains("exp")) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou cannot use pets in this region."));
      return;
    } 
    boolean message = false;
    for (PetBuilder builder : builders) {
      if (builder.getPet().tryCooldown(player, builder.getLevel())) {
        message = true;
        builder.getPet().applyActiveEffect(player, builder.getLevel());
        builder.getPet().applyCooldown(player, builder.getLevel());
      } 
    } 
    if (message) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("You have activated your Pet Holster."));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */