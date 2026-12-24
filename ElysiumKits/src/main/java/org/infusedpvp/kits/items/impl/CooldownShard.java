package org.infusedpvp.kits.items.impl;

import com.earth2me.essentials.User;
import java.util.HashSet;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.manager.KitManager;
import org.infusedpvp.kits.struct.KitData;

public class CooldownShard extends ClickItem {
  public String getName() {
    return "cooldown_shard";
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.PRISMARINE_SHARD).name("&8» &5&lCooldown Shard &8«").lore("", "&7&oResets all of your kit cooldowns.", "", "&fRight click this item to use it!");
  }
  
  public boolean onClick(Player player, ItemStack itemStack, Action action) {
    if (!action.name().contains("RIGHT"))
      return false; 
    User user = FeaturesPlugin.getInstance().getEssentials().getUser(player);
    HashSet<String> kits = new HashSet<>(user.getKitTimestamps().keySet());
    for (String kit : kits) {
      KitData data = KitManager.getInstance().findKit(kit);
      if (data == null || !data.isAllowCDShards())
        continue; 
      user.setKitTimestamp(kit, 0L);
    } 
    player.sendMessage(KitsPlugin.prefix("You have reset all your Kit and GKit cooldowns!"));
    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */