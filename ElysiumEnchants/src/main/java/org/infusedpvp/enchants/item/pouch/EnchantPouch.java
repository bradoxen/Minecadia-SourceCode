package org.infusedpvp.enchants.item.pouch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.RandomUtil;

public class EnchantPouch {
  private static final Material BOOK_MATERIAL = Material.GLASS_BOTTLE;
  
  public static List<String> excludedEnchants = Arrays.asList("Spectral", "Natures Wrath", "Phoenix", "Rogue", "Planetary Deathbringer", "Omni Judgement", "Killstreak", "Shadow Assassin", "Allergy", "Cursed Mark", "Ghostbuster", "Halloweenify", "Godly Health Boost", "Kingslayer", "Mjolnir", "Pyromaniac", "Rot And Decay", "Chef");
  
  public static boolean isEnchantPouch(ItemStack itemStack) {
    return (itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().endsWith("Rune Pouch") && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().get(1).contains("A pouch") && itemStack.getItemMeta().getLore().get(1).contains(" holds a random"));
  }
  
  public static Rarity getRarity(ItemStack itemStack) {
    String displayName = itemStack.getItemMeta().getDisplayName();
    if (displayName.contains("Halloween"))
      return null; 
    return Arrays.stream(Rarity.values()).filter(rarity -> displayName.startsWith(rarity.getColor().toString())).findFirst().orElse(null);
  }
  
  public static ItemStack getEnchantPouch(Rarity rarity) {
    String displayName;
    if (rarity != null) {
      displayName = rarity.getColor() + ChatColor.BOLD.toString() + rarity.getName();
    } else {
      displayName = StringUtil.color("&6&lHalloween");
    } 
    ItemBuilder itemBuilder = new ItemBuilder(BOOK_MATERIAL).name(displayName + " &7Rune Pouch").lore("", "&fA pouch which holds a random", "&fassortment of " + ChatColor.BOLD + rarity.getColor() + rarity.getName(), "&fenchantment runes.", "", "&7&oRight click me to gain", "&7&oyour enchantment runes.", "");
    ItemMeta meta = itemBuilder.getItemMeta();
    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
    itemBuilder.setItemMeta(meta);
    return itemBuilder;
  }
  
  public static List<ItemStack> getPouchLoot(Rarity rarity) {
    if (rarity == null) {
      EnchantType randomHalloween = Stream.of(EnchantType.ICE_ASPECT).skip(ThreadLocalRandom.current().nextInt(3)).findAny().get();
      return Collections.singletonList(EnchantBook.get().getEnchantBook(randomHalloween.getEnchant(), RandomUtil.getRandInt(1, randomHalloween.getEnchant().getMaxLevel())));
    } 
    int count = RandomUtil.getRandInt(1, 3);
    if (rarity == Rarity.CURSED || rarity == Rarity.HEROIC)
      count = 1; 
    List<EnchantType> enchantTypes = EnchantType.fromRarity(rarity).stream()
      .filter(enchantType -> 
        (!enchantType.isEnchantDisabled() && 
        !excludedEnchants.contains(enchantType.getName())))
      
      .collect(Collectors.toList());
    if (rarity == Rarity.EXPEDITION)
      for (Rarity rarities : Rarity.values()) {
        for (EnchantType enchant : EnchantType.fromRarity(rarities)) {
          if (enchant.getEnchant().getInfo().expeditionEnchant())
            enchantTypes.add(enchant); 
        } 
      }  
    if (enchantTypes.isEmpty())
      return Collections.emptyList(); 
    List<ItemStack> loot = new ArrayList<>();
    IntStream.range(0, count).forEach(i -> {
          EnchantType enchantType = enchantTypes.get(RandomUtil.getRandInt(0, enchantTypes.size() - 1));
          if (enchantType.isEnchantDisabled())
            return; 
          InfusedEnchant enchant = enchantType.getEnchant();
          int level = (rarity != Rarity.CURSED && rarity != Rarity.HEROIC) ? enchant.getInfo().maxLevel() : RandomUtil.getRandInt(1, enchant.getInfo().maxLevel());
          int successRate = RandomUtil.getRandInt(20, 95);
          int destroyRate = RandomUtil.getRandInt(1, 100);
          if (rarity == Rarity.EXPEDITION) {
            loot.add(EnchantBook.get().getEnchantBook(enchant, level, successRate, destroyRate, true));
          } else {
            loot.add(EnchantBook.get().getEnchantBook(enchant, level, successRate, destroyRate, false));
          } 
        });
    return loot;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */