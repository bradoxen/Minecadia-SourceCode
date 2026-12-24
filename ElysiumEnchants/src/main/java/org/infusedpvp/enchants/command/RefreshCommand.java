package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.enchanting.EListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;

@CommandAlias("refresh")
public class RefreshCommand extends BaseCommand {
  private final Map<UUID, Cooldown> cooldownMap = new HashMap<>();
  
  @Default
  public void onDefault(Player player) {
    Cooldown cooldown = this.cooldownMap.get(player.getUniqueId());
    if (cooldown != null && !cooldown.isOver()) {
      player.sendMessage(Enchants.prefix("&cYou are still on cooldown for &c&l{0}&c.", cooldown.getFormattedTime()));
      return;
    } 
    List<ItemStack> armor = new ArrayList<>();
    Collections.addAll(armor, player.getEquipment().getArmorContents());
    if (armor.isEmpty()) {
      player.sendMessage(Enchants.prefix("&cYou are not wearing any armor!"));
      return;
    } 
    Map<CustomEnchantment, Integer> enchants = new HashMap<>(EListener.getValidEnchantments(armor));
    if (enchants.isEmpty()) {
      player.sendMessage(Enchants.prefix("&cYou do not have any enchants equipped!"));
      return;
    } 
    for (Map.Entry<CustomEnchantment, Integer> data : enchants.entrySet())
      data.getKey().applyUnequipEffect(player, data.getValue()); 
    for (Map.Entry<CustomEnchantment, Integer> data : enchants.entrySet())
      data.getKey().applyEquipEffect(player, data.getValue()); 
    player.sendMessage(Enchants.prefix("&aYou have successfully refreshed your enchant buffs."));
    player.playSound(player.getLocation(), Sound.DRINK, 1.0F, 1.5F);
    this.cooldownMap.put(player.getUniqueId(), new Cooldown(60L));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */