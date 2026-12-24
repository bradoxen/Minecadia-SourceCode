package org.infusedpvp.armorsets.items;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.clickitems.ClickItem;

public class MysteryArmorSet extends ClickItem {
  public String getName() {
    return "mystery_armor_set";
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.CHEST).name("&6&lMystery &e&lArmor Set").amount(1).lore("", "&fLeft click to view all", "&farmor sets.", "&fRight click me to receive", "&fa mystery armor set.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
  }
  
  public boolean onClick(Player player, ItemStack itemStack, Action action) {
    if (action.name().contains("LEFT")) {
      player.chat("/armorsets");
    } else if (action.name().contains("RIGHT")) {
      List<ArmorSet> sets = new ArrayList<>(ArmorSetPlugin.getInstance().getArmorSetRegistry().getRegisteredSets());
      sets.removeIf(set -> ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(set));
      rig(sets);
      ArmorSet armorSet = sets.get(RandomUtil.getRandInt(0, sets.size() - 1));
      ItemStack item = armorSet.getRedeemItem(false);
      InvUtil.addItems(player, item);
      player.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&7You've received the {0} &7armor set!", ItemNames.lookup(item)), false));
      return true;
    } 
    return false;
  }
  
  public void rig(List<ArmorSet> sets) {
    sets.removeIf(set -> (set instanceof org.infusedpvp.armorsets.sets.types.InfernoSet || set instanceof org.infusedpvp.armorsets.sets.types.RoverSet || set instanceof org.infusedpvp.armorsets.sets.types.ColossalSet || set instanceof org.infusedpvp.armorsets.sets.types.DiabloSet || set instanceof org.infusedpvp.armorsets.sets.types.WraithSet || set instanceof org.infusedpvp.armorsets.sets.types.MagmaSet || set instanceof org.infusedpvp.armorsets.sets.types.NovaSet || set instanceof org.infusedpvp.armorsets.sets.types.KothSet || set instanceof org.infusedpvp.armorsets.sets.types.WardenSet || set instanceof org.infusedpvp.armorsets.sets.types.LeviathanSet || set instanceof org.infusedpvp.armorsets.sets.types.nextmap.DemonicSet || set instanceof org.infusedpvp.armorsets.sets.types.RogueSet || set instanceof org.infusedpvp.armorsets.sets.types.BlizzardSet));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */