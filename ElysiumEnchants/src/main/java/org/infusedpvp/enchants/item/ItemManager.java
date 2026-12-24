package org.infusedpvp.enchants.item;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.item.crystals.SlotCrystal;
import org.infusedpvp.enchants.item.misc.HolyWater;
import org.infusedpvp.enchants.item.orbs.ArmorOrb;
import org.infusedpvp.enchants.item.orbs.WeaponOrb;
import org.infusedpvp.enchants.item.scroll.BlackScroll;
import org.infusedpvp.enchants.item.scroll.CleanseScroll;
import org.infusedpvp.enchants.item.scroll.FounderScroll;
import org.infusedpvp.enchants.item.scroll.HolyWhiteScroll;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.item.scroll.TransmogScroll;
import org.infusedpvp.enchants.item.scroll.WhiteScroll;
import org.infusedpvp.enchants.item.shard.DepthStriderShard;
import org.infusedpvp.enchants.util.LogUtil;

public class ItemManager {
  private static final Map<Class<? extends ApplicableItem>, ApplicableItem> itemsByClazz = new HashMap<>();
  
  public static void registerItems() {
    LogUtil.info("Attempting to register {0} item{1}...", (ItemType.values()).length, ((ItemType.values()).length == 1) ? "" : "s");
    for (ItemType itemType : ItemType.values()) {
      ApplicableItem item = itemType.getItem();
      if (item instanceof Listener)
        Bukkit.getServer().getPluginManager().registerEvents((Listener)item, Enchants.getInstance());
      itemsByClazz.put(itemType.getItemClass(), item);
    } 
    LogUtil.info("Successfully registered {0} item{1}.", (ItemType.values()).length, ((ItemType.values()).length == 1) ? "" : "s");
  }
  
  public static <T> T get(Class<T> itemClass) {
    return (T)itemsByClazz.get(itemClass);
  }
  
  public static ApplicableItem get(String string) {
    return Arrays.stream(ItemType.values())
      .map(ItemType::getItem)
      .filter(item -> item.getName().equalsIgnoreCase(string))
      .findFirst()
      .orElse(null);
  }
  
  public static SlotCrystal slotCrystal() {
    return (SlotCrystal)itemsByClazz.get(SlotCrystal.class);
  }
  
  public static ArmorOrb armorOrb() {
    return (ArmorOrb)itemsByClazz.get(ArmorOrb.class);
  }
  
  public static WeaponOrb weaponOrb() {
    return (WeaponOrb)itemsByClazz.get(WeaponOrb.class);
  }
  
  public static EnchantBook enchantBook() {
    return (EnchantBook)itemsByClazz.get(EnchantBook.class);
  }
  
  public static BlackScroll blackScroll() {
    return (BlackScroll)itemsByClazz.get(BlackScroll.class);
  }
  
  public static WhiteScroll whiteScroll() {
    return (WhiteScroll)itemsByClazz.get(WhiteScroll.class);
  }
  
  public static StatTrackerScroll statTrackerScroll() {
    return (StatTrackerScroll)itemsByClazz.get(StatTrackerScroll.class);
  }
  
  public static CleanseScroll cleanseScroll() {
    return (CleanseScroll)itemsByClazz.get(CleanseScroll.class);
  }
  
  public static TransmogScroll transmogScroll() {
    return (TransmogScroll)itemsByClazz.get(TransmogScroll.class);
  }
  
  public static HolyWhiteScroll AngelOfDeathScroll() {
    return (HolyWhiteScroll)itemsByClazz.get(HolyWhiteScroll.class);
  }
  
  public static FounderScroll founderScroll() {
    return (FounderScroll)itemsByClazz.get(FounderScroll.class);
  }
  
  public static HolyWater holyWater() {
    return (HolyWater)itemsByClazz.get(HolyWater.class);
  }
  
  public static DepthStriderShard depthShard() {
    return (DepthStriderShard)itemsByClazz.get(DepthStriderShard.class);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */