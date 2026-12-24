package org.infusedpvp.enchants.menu;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.rit.sucy.CustomEnchantment;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.event.BookBlendEvent;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.item.scroll.BlackScroll;

public class BlenderMenu {
  public static int COST = 5000;
  
  public static Map<UUID, BlenderMenu> CACHE = new HashMap<>();
  
  private static final ItemStack ENCHANT_REQUIRED = new ItemBuilder(Material.STAINED_GLASS_PANE, (byte)14).name("&5&lRUNE REQUIRED").lore("", "&7Place either an &dEnchant Book &7or", "&cBlack Scroll &7to blend it.", " ");
  
  private static final ItemStack RESULT_COST = new ItemBuilder(Material.STAINED_GLASS_PANE, (byte)10).name("&6&lBLEND COST").lore("", "&7This magical blender is not free.", "&7It will require some XP to", "&7get your blended item.", " ", "&e&lCOST &f??? XP", "");
  
  private static final ItemStack RESULT_NO_COST = new ItemBuilder(Material.STAINED_GLASS_PANE, (byte)10).name("&5&lBlend Cost").lore("&7This magical blender is free.", "&7With the powers of the Galacic Outpost.", " ", "&5❙ &fCost: &d5000 XP", " ", "&aClick to confirm the purchase.").glow();
  
  private final Player player;
  
  private Inventory inventory;
  
  private ItemStack enchantOne;
  
  private ItemStack enchantTwo;
  
  public BlenderMenu(Player player) {
    this.player = player;
  }
  
  public void open() {
    CACHE.put(this.player.getUniqueId(), this);
    this.inventory = Bukkit.createInventory(null, 45, "Rune Blender");
    for (int i = 0; i < 45; i++) {
      if (i != getEnchantSlotOne() && i != getEnchantSlotTwo() && 
        i != getResultSlot())
        this.inventory.setItem(i, Button.PLACEHOLDER.getStack()); 
    } 
    updateInventory();
    this.player.openInventory(this.inventory);
  }
  
  public int getEnchantSlotOne() {
    return 12;
  }
  
  public int getEnchantSlotTwo() {
    return 14;
  }
  
  public int getResultSlot() {
    return 31;
  }
  
  public void end(boolean cancelled) {
    CACHE.remove(this.player.getUniqueId());
    this.player.closeInventory();
    if (cancelled) {
      if (this.enchantOne != null)
        PlayerUtils.giveOrDropProtectedItem(this.player, this.enchantOne, -1); 
      if (this.enchantTwo != null)
        PlayerUtils.giveOrDropProtectedItem(this.player, this.enchantTwo, -1); 
      this.player.sendMessage(Enchants.prefix("Enchant blending process cancelled."));
    } else {
      ItemStack result = getResult();
      PlayerUtils.giveOrDropProtectedItem(this.player, result, -1);
      BookBlendEvent event = new BookBlendEvent(this.player, this.enchantOne, this.enchantTwo, result);
      event.call();
      this.player.sendMessage(Enchants.prefix("Enchant blending process successful!"));
    } 
    this.player.updateInventory();
    EnchantBook.get().playSound(this.player, !cancelled);
  }
  
  public void updateInventory() {
    ItemStack displayResult;
    this.inventory.setItem(getEnchantSlotOne(), (this.enchantOne != null) ? this.enchantOne : ENCHANT_REQUIRED);
    this.inventory.setItem(getEnchantSlotTwo(), (this.enchantTwo != null) ? this.enchantTwo : ENCHANT_REQUIRED);
    ItemStack result = getResult();
    if (result == null) {
      FPlayer fPlayer = FPlayers.getInstance().getByPlayer(this.player);
      displayResult = RESULT_COST;
    } else {
      displayResult = result;
    } 
    this.inventory.setItem(getResultSlot(), displayResult);
    this.player.updateInventory();
  }
  
  public ItemStack getResult() {
    if (this.enchantOne == null || this.enchantTwo == null)
      return null; 
    BlackScroll blackScroll = BlackScroll.get();
    EnchantBook enchantBook = EnchantBook.get();
    if (enchantBook.isItem(this.enchantOne) && enchantBook.isItem(this.enchantTwo)) {
      CustomEnchantment enchantOne = enchantBook.getEnchant(this.enchantOne);
      CustomEnchantment enchantTwo = enchantBook.getEnchant(this.enchantTwo);
      if (enchantOne != enchantTwo)
        return null; 
      int i = enchantBook.getRate(this.enchantOne, false);
      int j = enchantBook.getRate(this.enchantTwo, false);
      int k = Math.max(10, (i + j) / 3);
      int m = enchantBook.getRate(this.enchantOne, true);
      int n = enchantBook.getRate(this.enchantTwo, true);
      int i1 = Math.max(m, n);
      int i2 = Math.min(m, n);
      int i3 = Math.min(100, i1 + i2 / 4);
      int newLevel = Math.max(enchantBook.getLevel(this.enchantOne), enchantBook.getLevel(this.enchantTwo));
      return enchantBook.getEnchantBook((InfusedEnchant)enchantOne, newLevel, i3, k, false);
    } 
    if (!blackScroll.isItem(this.enchantOne) || !blackScroll.isItem(this.enchantTwo))
      return null; 
    boolean heroicOne = blackScroll.isHeroic(this.enchantOne);
    boolean heroicTwo = blackScroll.isHeroic(this.enchantTwo);
    if (heroicOne != heroicTwo)
      return null; 
    int destroyOne = blackScroll.getRate(this.enchantOne, false);
    int destroyTwo = blackScroll.getRate(this.enchantTwo, false);
    int newDestroy = Math.max(10, (destroyOne + destroyTwo) / 3);
    int successOne = blackScroll.getRate(this.enchantOne, true);
    int successTwo = blackScroll.getRate(this.enchantTwo, true);
    int highestSuccess = Math.max(successOne, successTwo);
    int lowestSuccess = Math.min(successOne, successTwo);
    int newSuccess = Math.min(100, highestSuccess + lowestSuccess / 4);
    return blackScroll.getBlackScroll(newSuccess, newDestroy, heroicOne);
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public static int getCOST() {
    return COST;
  }
  
  public Inventory getInventory() {
    return this.inventory;
  }
  
  public ItemStack getEnchantOne() {
    return this.enchantOne;
  }
  
  public static Map<UUID, BlenderMenu> getCACHE() {
    return CACHE;
  }
  
  public static ItemStack getEnchantRequired() {
    return ENCHANT_REQUIRED;
  }
  
  public ItemStack getEnchantTwo() {
    return this.enchantTwo;
  }
  
  public static ItemStack getResultCost() {
    return RESULT_COST;
  }
  
  public static ItemStack getResultNoCost() {
    return RESULT_NO_COST;
  }
  
  public void setEnchantTwo(ItemStack enchantTwo) {
    this.enchantTwo = enchantTwo;
  }
  
  public void setEnchantOne(ItemStack enchantOne) {
    this.enchantOne = enchantOne;
  }
  
  public void setInventory(Inventory inventory) {
    this.inventory = inventory;
  }
  
  public static void setCOST(int COST) {
    BlenderMenu.COST = COST;
  }
  
  public static void setCACHE(Map<UUID, BlenderMenu> CACHE) {
    BlenderMenu.CACHE = CACHE;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */