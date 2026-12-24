package org.infusedpvp.modules.modules.types;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.HeroicArmorAPI;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "ARMOR_SWAP")
public class ArmorSwapModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.MONITOR)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    if (player.getGameMode() == GameMode.CREATIVE)
      return; 
    ItemStack itemStack = player.getInventory().getItemInHand();
    if (!MaterialUtil.isArmor(itemStack.getType()))
      return; 
    String itemName = itemStack.getType().name();
    if (!itemName.endsWith("_HELMET") && !itemName.endsWith("_CHESTPLATE") && !itemName.endsWith("_LEGGINGS") && !itemName.endsWith("_BOOTS"))
      return; 
    ItemStack currentArmorPiece = null;
    boolean isRainbowArmor = checkArmor(itemStack);
    switch (itemStack.getType()) {
      case DIAMOND_HELMET:
        currentArmorPiece = player.getInventory().getHelmet();
        break;
      case DIAMOND_CHESTPLATE:
        currentArmorPiece = player.getInventory().getChestplate();
        break;
      case DIAMOND_LEGGINGS:
        currentArmorPiece = player.getInventory().getLeggings();
        break;
      case DIAMOND_BOOTS:
        currentArmorPiece = player.getInventory().getBoots();
        break;
    } 
    if (isRainbowArmor || (currentArmorPiece != null && checkArmor(currentArmorPiece))) {
      player.sendMessage(StringUtil.color("&cYou can't quick replace Rainbow armor."));
      return;
    } 
    switch (itemStack.getType()) {
      case DIAMOND_HELMET:
        player.getInventory().setHelmet(itemStack);
        break;
      case DIAMOND_CHESTPLATE:
        player.getInventory().setChestplate(itemStack);
        break;
      case DIAMOND_LEGGINGS:
        player.getInventory().setLeggings(itemStack);
        break;
      case DIAMOND_BOOTS:
        player.getInventory().setBoots(itemStack);
        break;
    } 
    PlayerUtils.playSound(player, Sound.NOTE_PLING, 0.75F);
    player.getInventory().setItemInHand(currentArmorPiece);
    player.updateInventory();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onItemDamage(PlayerItemDamageEvent event) {
    ItemStack itemStack = event.getItem();
    if (itemStack == null || !MaterialUtil.isArmor(itemStack))
      return; 
    double chance = RandomUtil.getRandDouble(0.01D, 10.0D);
    if (RandomUtil.getChance(chance))
      return; 
    event.setCancelled(true);
  }
  
  private boolean checkArmor(ItemStack itemStack) {
    HeroicArmorAPI api = ArmorSetPlugin.getInstance().getApi();
    return (itemStack != null && itemStack.getType() != Material.AIR && api.isRainbowArmor(itemStack));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */