package org.infusedpvp.armorsets.items;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.types.clickitems.ClickItem;

public class MysteryHeroicUpgradeItem extends ClickItem {
  public String getName() {
    return "mystery_heroic_upgrade";
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.INK_SACK, DyeColor.RED.getDyeData()).name("&4&lMystery &c&lHeroic &4&lUpgrade").lore(" ", "&fRight click me to receive a mystery", "&fheroic upgrade.", " ").flag(ItemFlag.HIDE_ATTRIBUTES);
  }
  
  public boolean onClick(Player player, ItemStack itemStack, Action action) {
    boolean armorSet = RandomUtil.getChance(30.0D);
    if (armorSet) {
      List<ArmorSet> sets = new ArrayList<>(ArmorSetPlugin.getInstance().getArmorSetRegistry().getRegisteredSets());
      sets.removeIf(set -> ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(set));
      ArmorSet randomSet = sets.get(RandomUtil.getRandInt(0, sets.size() - 1));
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "heroicarmor armorset " + player.getName() + " " + randomSet.getInternalName() + " " + RandomUtil.getRandInt(30, 100));
    } else {
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "heroicarmor normal " + player.getName() + " " + RandomUtil.getRandInt(30, 100));
    } 
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */