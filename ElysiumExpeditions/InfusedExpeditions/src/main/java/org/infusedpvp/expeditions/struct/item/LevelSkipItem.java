package org.infusedpvp.expeditions.struct.item;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class LevelSkipItem extends ClickItem {
  public String getName() {
    return "single_level_skip";
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.DIAMOND).name("&6&lExpedition Level Skip").lore("", "&fThis item allows you to skip your", "&fcurrent expedition level and", "&finstantly go to the next level.");
  }
  
  public boolean onClick(Player p, ItemStack itemStack, Action action) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(p.getUniqueId());
    if (profile.getExpeditionLevels() >= 100) {
      p.sendMessage(ExpeditionPlugin.prefix("&cYou are already level 100 or higher."));
      return false;
    } 
    profile.setExpeditionLevels(profile.getExpeditionLevels() + 1);
    p.sendMessage(ExpeditionPlugin.prefix("You've leveled up to level &7&l{0}&7!", profile.getExpeditionLevels()));
    PlayerUtils.playSound(p, Sound.LEVEL_UP, 1.0F);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */