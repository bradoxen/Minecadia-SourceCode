package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.Enchants;

@CommandPermission("enforced.admin")
public class EnchantPasteCommand extends BaseCommand {
  private final Map<UUID, Map<CustomEnchantment, Integer>> clipboards = new HashMap<>();
  
  @CommandAlias("copy|copyenchants")
  public void onCopy(Player player) {
    if (setClipboard(player)) {
      player.sendMessage(Enchants.prefix("&AYou have successfully copied the enchants!"));
      return;
    } 
    player.sendMessage(Enchants.prefix("&cMake sure you are holding an item."));
  }
  
  @CommandAlias("paste|pasteenchants")
  public void onPaste(Player player) {
    if (applyClipboard(player)) {
      player.sendMessage(Enchants.prefix("&AYou have successfully pasted the enchants!"));
      return;
    } 
    player.sendMessage(Enchants.prefix("&cMake sure you are holding an item and that your clipboard isn't empty."));
  }
  
  public boolean setClipboard(Player player) {
    ItemStack is = player.getItemInHand();
    if (is == null)
      return false; 
    if (is.getType() == Material.AIR)
      return false; 
    this.clipboards.put(player.getUniqueId(), EnchantmentAPI.getEnchantments(is));
    return true;
  }
  
  public Map<CustomEnchantment, Integer> getClipboard(Player player) {
    Map<CustomEnchantment, Integer> clipboard = this.clipboards.get(player.getUniqueId());
    if (clipboard == null)
      clipboard = new HashMap<>(); 
    return clipboard;
  }
  
  public boolean applyClipboard(Player who) {
    ItemStack is = who.getItemInHand();
    if (is == null)
      return false; 
    if (is.getType() == Material.AIR)
      return false; 
    Map<CustomEnchantment, Integer> clipboard = getClipboard(who);
    clipboard.forEach((enchant, level) -> 
        enchant.addToItem(is, level));
    return (clipboard.size() != 0);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */