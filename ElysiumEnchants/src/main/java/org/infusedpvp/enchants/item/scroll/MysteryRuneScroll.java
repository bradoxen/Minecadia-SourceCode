package org.infusedpvp.enchants.item.scroll;

import com.infusedpvp.commons.nbt.NBTItem;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.service.ERomanNumeral;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.RandomUtil;

public class MysteryRuneScroll {
  public static ItemStack createItem(Map<CustomEnchantment, Integer> map, int successRange1, int successRange2, int failRange1, int failRange2) {
    ItemBuilder builder = new ItemBuilder(Material.NETHER_STAR);
    builder.name("&8» &f&lMystery Rune &8«");
    builder.lore("&7This holds a collection of enchants");
    builder.lore("&7from which a mystery enchant will");
    builder.lore("&7be bestowed upon the collector.");
    builder.lore("");
    builder.lore("&f&lAPPLY RATES");
    builder.lore("&a" + successRange1 + " - " + successRange2 + "% SUCCESS");
    builder.lore("&c" + failRange1 + " - " + failRange2 + "% DESTROY");
    builder.lore("");
    builder.lore("&f&lENCHANTS");
    List<String> serial = new ArrayList<>();
    for (Map.Entry<CustomEnchantment, Integer> entry : map.entrySet()) {
      Rarity rarity = EnchantType.fromName(entry.getKey().name()).getRarity();
      builder.lore(rarity.getColor() + entry.getKey().name() + " " + ERomanNumeral.numeralOf(entry.getValue()));
      serial.add(entry.getKey().name() + "@" + entry.getValue());
    } 
    builder.glow();
    NBTItem item = new NBTItem(builder);
    item.setString("mysteryRune", serializeList(serial));
    item.setInteger("mysterySuccess", RandomUtil.getRandInt(successRange1, successRange2));
    item.setInteger("mysteryFail", RandomUtil.getRandInt(failRange1, failRange2));
    return item.getItem();
  }
  
  public static boolean isItem(ItemStack cursor) {
    if (cursor == null || cursor.getType().equals(Material.AIR))
      return false; 
    return new NBTItem(cursor).hasKey("mysteryRune");
  }
  
  public static ItemStack getBook(Player player, ItemStack item) {
    if (!isItem(item))
      return null; 
    NBTItem nbtItem = new NBTItem(item);
    List<String> serial = deserializeList(nbtItem.getString("mysteryRune"));
    if (serial.isEmpty())
      return null; 
    String toDe = serial.get(RandomUtil.getRandInt(0, serial.size() - 1));
    String enchantName = toDe.split("@")[0];
    int level = Integer.parseInt(toDe.split("@")[1]);
    EnchantType enchantType = EnchantType.fromName(enchantName);
    if (enchantType == null)
      return null; 
    player.sendMessage(Enchants.prefix("You have discovered a '" + enchantType.getDisplay() + " " + ERomanNumeral.numeralOf(level) + "&7' Rune!"));
    return EnchantBook.get().getEnchantBook(enchantType.getEnchant(), level, nbtItem.getInteger("mysterySuccess"), nbtItem.getInteger("mysteryFail"), false);
  }
  
  private static String serializeList(List<String> list) {
    return String.join(";", list);
  }
  
  private static List<String> deserializeList(String serialized) {
    if (serialized == null || serialized.isEmpty())
      return new ArrayList<>(); 
    return Arrays.asList(serialized.split(";"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */