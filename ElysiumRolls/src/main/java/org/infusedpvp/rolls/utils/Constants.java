package org.infusedpvp.rolls.utils;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.infusedpvp.commons.item.ItemBuilder;

public class Constants {
   public static final ItemBuilder ROLL;
   public static final ItemBuilder redGlass;
   public static final ItemBuilder REWARD;
   public static final ItemBuilder POOL;
   public static final ItemBuilder HOWTOPLAY;
   public static final ItemBuilder ROLLALL;

   static {
      ROLL = (new ItemBuilder(Material.MAGMA_CREAM)).name("&c&lSpin (&70 Tickets&c&l)").lore(new String[]{"&7Insert a Roll Ticket to", "&7begin a spin."});
      redGlass = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name("&6&lReward Slot").lore(new String[]{"&7The item which lands on this slot", "&7will be your reward."}).durability(DyeColor.RED.getWoolData());
      REWARD = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name("&6&lReward Slot").lore("&7This row contains your rewards.").durability(DyeColor.RED.getWoolData());
      POOL = (new ItemBuilder(Material.ENCHANTMENT_TABLE)).name("&b&lLoot Table").lore(new String[]{"&7Click to view what the Roll", "&7Casino has to offer!", "", "&7Left-Click to view Regular."});
      HOWTOPLAY = (new ItemBuilder(Material.BOOK)).name("&b&lHow to Play").lore(new String[]{"&e&l1. &7Place up to 3 Roll Tickets into", "&7the respective slots from your inventory.", "", "&e&l2. &7Click spin to start the roll in", "&7return for rewards.", "", "&e&l3. &7Once the roll has commenced, the item", "&7that is landed on will be your reward."});
      ROLLALL = (new ItemBuilder(Material.STAINED_GLASS_PANE)).durability(DyeColor.LIME.getWoolData()).name("&a&lRoll All Tickets").lore(new String[]{"&7Click to roll all the available", "&7roll tickets in your inventory!", "", "&7Left-Click to roll Regular."});
   }
}
