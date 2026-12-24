package org.infusedpvp.armorsets.items;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.DiamondHook;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.clickitems.ClickItem;

public class MysteryHookExtraSharpnessItem extends ClickItem {
  public String getName() {
    return "mystery_diamond_hook_extra_sharpness";
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.DIAMOND_HOE).name("&8» &b&lThe Diamond Hook &3(+1 Sharpness) &8«").enchantment(Enchantment.DAMAGE_ALL, 6).lore("").lore("&7A powerful hoe that has the ability", "&7to harness Axe & Sword enchants.", "", "&610 slots", "&6This hoe acts like a diamond sword.", "", "&7Right click to get a mystery", "&7armor set weapon effect.", "");
  }
  
  public boolean onClick(Player p0, ItemStack p1, Action p2) {
    if (p2.name().contains("LEFT")) {
      p0.sendMessage(ArmorSetPlugin.getPrefix("&fRight-Click inorder to receive a random hook!", false));
      return false;
    } 
    if (p2.name().contains("RIGHT")) {
      List<ArmorSet> sets = new ArrayList<>(ArmorSetPlugin.getInstance().getArmorSetRegistry().getRegisteredSets());
      sets.removeIf(set -> ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(set));
      rig(sets);
      ArmorSet chosen = sets.get(RandomUtil.getRandInt(0, sets.size() - 1));
      ItemStack item = DiamondHook.buildItem(chosen, 7, 6);
      p0.sendMessage(StringUtil.color("&b&lDiamond Hook &8⤖ &7Your Diamond Hook has taken the effect of the " + (chosen.getDisplayName().equals("&f&lKoth") ? "&f&l&ki&c&lK&6&l.&e&lO&2&l.&b&lT&5&l.&d&lH&f&l&ki&f&l" : (chosen.getDisplayName() + " &7armorset!"))));
      InvUtil.addItems(p0, item);
    } 
    return true;
  }
  
  public void rig(List<ArmorSet> sets) {
    sets.removeIf(set -> (set instanceof org.infusedpvp.armorsets.sets.types.InfernoSet || set instanceof org.infusedpvp.armorsets.sets.types.RoverSet || set instanceof org.infusedpvp.armorsets.sets.types.ColossalSet || set instanceof org.infusedpvp.armorsets.sets.types.DiabloSet || set instanceof org.infusedpvp.armorsets.sets.types.WraithSet || set instanceof org.infusedpvp.armorsets.sets.types.MagmaSet || set instanceof org.infusedpvp.armorsets.sets.types.BlizzardSet || set instanceof org.infusedpvp.armorsets.sets.types.KothSet || set instanceof org.infusedpvp.armorsets.sets.types.WardenSet || set instanceof org.infusedpvp.armorsets.sets.types.LeviathanSet || set instanceof org.infusedpvp.armorsets.sets.types.MarksManSet || set instanceof org.infusedpvp.armorsets.sets.types.nextmap.DemonicSet || set instanceof org.infusedpvp.armorsets.sets.types.RogueSet));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */