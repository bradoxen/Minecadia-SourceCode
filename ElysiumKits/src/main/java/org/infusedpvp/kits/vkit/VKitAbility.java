package org.infusedpvp.kits.vkit;

import com.infusedpvp.commons.nbt.NBTItem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.kits.KitsPlugin;

public abstract class VKitAbility {
  private final Map<UUID, Cooldown> cooldowns = new HashMap<>();
  
  private final String name;
  
  public Map<UUID, Cooldown> getCooldowns() {
    return this.cooldowns;
  }
  
  public String getName() {
    return this.name;
  }
  
  public VKitAbility(String name) {
    this.name = name;
  }
  
  public ItemStack applyToItem(ItemStack item) {
    ItemBuilder builder = new ItemBuilder(item);
    builder.lore("&b&l&nRELIC ABILITY");
    for (String lore : getAbilityLore())
      builder.lore(lore); 
    NBTItem nbtItem = new NBTItem(builder);
    nbtItem.setString("relicAbility", this.name);
    return nbtItem.getItem();
  }
  
  public void useAbility(Player user) {}
  
  public void activate(Player user) {
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver()) {
      user.sendMessage(KitsPlugin.prefixVKit("&cYou are currently on a cooldown for {0}.", cooldown.getFormattedTime()));
      return;
    } 
    user.sendMessage(KitsPlugin.prefixVKit("You have used your {0} &7ability.", getDisplayName()));
    user.playSound(user.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
    useAbility(user);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(300L));
  }
  
  public void sendMessage(Player user, String ability) {
    String finalMessage = KitsPlugin.prefixVKit(ability + " &7{0}", user.getName());
    user.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(finalMessage));
    user.sendMessage(finalMessage);
  }
  
  public abstract List<String> getAbilityLore();
  
  public abstract String getDisplayName();
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */