package org.infusedpvp.enchants.item.books;

import com.infusedpvp.commons.nbt.NBTItem;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import com.rit.sucy.service.ERomanNumeral;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.event.ApplicableItemApplyEvent;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.item.crystals.SlotCrystal;
import org.infusedpvp.enchants.item.orbs.ArmorOrb;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.item.scroll.WhiteScroll;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class EnchantBook extends ApplicableItem {
  private final Material BOOK_MATERIAL;
  
  public EnchantBook() {
    super("Enchant");
    this.BOOK_MATERIAL = Material.EMERALD;
  }
  
  public static EnchantBook get() {
    return ItemManager.enchantBook();
  }
  
  public int getLevel(ItemStack itemStack) {
    return StringUtil.stringToInt(ChatColor.stripColor(itemStack.getItemMeta().getLore().get(itemStack.getItemMeta().getLore().indexOf(itemStack.getItemMeta().getLore().stream().filter(it -> it.contains("Level")).findFirst().orElse(null)))).split(" ")[1]);
  }
  
  public int getRate(ItemStack itemStack, boolean success) {
    return StringUtil.stringToInt(ChatColor.stripColor(itemStack.getItemMeta().getLore().get(itemStack.getItemMeta().getLore().indexOf(itemStack.getItemMeta().getLore().stream().filter(it -> ((success && it.contains("Success Rate")) || (!success && it.contains("Destroy Rate")))).findFirst().orElse(null))).split(" ")[0]));
  }
  
  public CustomEnchantment getEnchant(ItemStack itemStack) {
    if (!isItem(itemStack))
      return null; 
    String displayName = itemStack.getItemMeta().getDisplayName();
    String enchantName = ChatColor.stripColor(displayName.split(ChatColor.UNDERLINE.toString())[1]);
    return EnchantmentAPI.getEnchantment(enchantName.substring(0, enchantName.lastIndexOf(' ')));
  }
  
  public ItemStack getEnchantBook(InfusedEnchant enchant, int level) {
    return getEnchantBook(enchant, level, RandomUtil.getRandInt(20, 95), RandomUtil.getRandInt(10, 90), false);
  }
  
  public ItemStack getEnchantBook(InfusedEnchant enchant, int level, int successRate, int destroyRate, boolean expedition) {
    if (level > enchant.getInfo().maxLevel())
      level = enchant.getInfo().maxLevel(); 
    Rarity rarity = EnchantType.fromName(enchant.name()).getRarity();
    boolean isLegOrLower = (rarity.ordinal() <= 4);
    ItemBuilder itemStack = new ItemBuilder(this.BOOK_MATERIAL).name(StringUtil.format("&fRune of {0}&l&n{1} {2}&r", rarity.getColor(), enchant.name(), ERomanNumeral.numeralOf(isLegOrLower ? enchant.getInfo().maxLevel() : level))).lore(StringUtil.format("&a{0}% Success Rate", isLegOrLower ? 100 : successRate)).lore(StringUtil.format("&c{0}% Destroy Rate", isLegOrLower ? 0 : destroyRate)).lore("&eLevel " + level)
      .lore("")
      .lore(StringUtil.formatLore(enchant.getInfo().description()))
      .lore("")
      .lore(ChatColor.GRAY + ChatColor.BOLD.toString() + enchant.getMaterialList().getDisplayName() + " &7Enchantment " + (expedition ? "&7&o(Expeditions)" : ""))
      .lore("&7&oPlace this rune on an item that")
      .lore("&7&ois applicable to enchant it.")
      .lore("");
    NBTItem item = new NBTItem(itemStack);
    item.setString("applicableItem", getName());
    if (expedition)
      item.setBoolean("expeditionRune", true); 
    return item.getItem();
  }
  
  public ItemStack getRandomEnchantBook(Rarity rarity) {
    return getRandomEnchantBook(rarity, false);
  }
  
  public ItemStack getRandomEnchantBook(Rarity rarity, boolean max) {
    List<EnchantType> byRarity = EnchantType.fromRarity(rarity);
    Collections.shuffle(byRarity);
    EnchantType enchantType = byRarity.get(ThreadLocalRandom.current().nextInt(byRarity.size()));
    if (enchantType.isEnchantDisabled())
      return getRandomEnchantBook(rarity, max); 
    InfusedEnchant enchant = enchantType.getEnchant();
    return getEnchantBook(enchant, max ? enchant.getInfo().maxLevel() : RandomUtil.getRandInt(1, enchant.getInfo().maxLevel()));
  }
  
  private EnchantResult tryEnchant(Player player, ItemStack itemStack, ItemStack cursor, InfusedEnchant enchant, int level) {
    EnchantType parentType = EnchantType.fromRequirement(enchant);
    if (parentType != null && EnchantmentAPI.itemHasEnchantment(itemStack, parentType.getEnchant().name())) {
      player.sendMessage(Enchants.prefix("&cThis enchantment cannot be applied to this item."));
      return EnchantResult.RETURN;
    } 
    if (enchant.getRequirement() == null && !enchant.canEnchantOnto(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis enchantment cannot be applied to this item."));
      return EnchantResult.RETURN;
    } 
    if (!EnchantmentAPI.itemHasEnchantment(itemStack, enchant.name()) && !enchant.canEnchantOnto(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis enchantment cannot be applied to this item."));
      return EnchantResult.RETURN;
    } 
    boolean isExpedition = new NBTItem(cursor).hasKey("expeditionRune");
    boolean isExpeditionPiece = (
      new NBTItem(itemStack).hasKey("expeditionArmor") || new NBTItem(itemStack).hasKey("expeditionArmorSet"));
    if ((isExpedition && !isExpeditionPiece) || (!isExpedition && isExpeditionPiece)) {
      player.sendMessage(Enchants.prefix("&cYou may only apply expedition custom enchants to expedition pieces."));
      return EnchantResult.RETURN;
    } 
    Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
    if (enchant.getRequirement() != null)
      enchants.remove(enchant.getRequirement()); 
    String displayName = MaterialList.fromItem(itemStack).getDisplayName().toLowerCase();
    int currentLevel = enchants.getOrDefault(enchant, -1);
    if (currentLevel >= level) {
      player.sendMessage(Enchants.prefix(StringUtil.format("&cYour {0} already has {1}this enchantment applied. ({2} {3})", displayName, (level == currentLevel) ? "" : "a higher level of", enchant.name(), ERomanNumeral.numeralOf(currentLevel))));
      playSound(player, false);
      return EnchantResult.RETURN;
    } 
    boolean isArmor = MaterialUtil.isArmor(itemStack);
    boolean isWeapon = MaterialUtil.isWeapon(itemStack);
    if (enchants.size() + 1 > 8 && currentLevel < 0 && (enchant.getRequirement() == null || !EnchantmentAPI.itemHasEnchantment(itemStack, enchant.getRequirement().name()))) {
      if (!ArmorOrb.get().hasArmorOrb(itemStack)) {
        if (isArmor) {
          player.sendMessage(Enchants.prefix("&fA piece of armor can only have &c&n{0}&r&f custom enchantments applied at once. Place an &bArmor Orb&f on this item to allow the application of an extra enchantment.", 8));
        } else if (isWeapon) {
          player.sendMessage(Enchants.prefix("&fA weapon can only have &c&n{0}&r&f custom enchantments applied at once. Place a &bWeapon Orb&f on this item to allow the application of an extra enchantment.", 10));
        } else {
          player.sendMessage(Enchants.prefix("&fAn item can only have &c&n{0}&r&f custom enchantments applied at once.", 10));
        } 
        return EnchantResult.RETURN;
      } 
      ArmorOrb.get().removeFromItem(itemStack);
    } 
    int successRate = getRate(cursor, true);
    int destroyRate = getRate(cursor, false);
    if (player.hasPermission("rank.galactic"))
      successRate = Math.min(100, successRate + 10); 
    EnchantType enchantType = EnchantType.fromName(enchant.name());
    boolean isHeroic = (enchantType.getRarity() == Rarity.HEROIC);
    if (RandomUtil.getChance(successRate)) {
      if (isHeroic) {
        InfusedEnchant requirement = enchantType.getEnchant().getRequirement();
        if (requirement != null && EnchantmentAPI.itemHasEnchantment(itemStack, requirement.name()))
          requirement.removeFromItem(itemStack); 
      } else {
        SlotCrystal.get().decrementSlots(itemStack);
      } 
      enchant.addToItem(itemStack, level);
      return EnchantResult.SUCCESS;
    } 
    if (RandomUtil.getChance(destroyRate)) {
      if (WhiteScroll.get().hasScroll(itemStack)) {
        player.sendMessage(Enchants.prefix("Your {0} would have been destroyed by your enchantment book, but your White Scroll saved it. However, your White Scroll was destroyed in the process.", displayName));
        WhiteScroll.get().removeFromItem(itemStack);
      } else {
        player.sendMessage(Enchants.prefix("&cYour {0} {1} destroyed by your enchantment book.", displayName, displayName.endsWith("s") ? "were" : "was"));
        player.getInventory().remove(itemStack);
        player.updateInventory();
      } 
    } else {
      player.sendMessage(Enchants.prefix("Your enchantment book has failed to apply. However, your {0} {1} not destroyed in the process.", displayName, displayName.endsWith("s") ? "were" : "was"));
    } 
    return EnchantResult.DESTROY;
  }
  
  public boolean overridesApplication() {
    return true;
  }
  
  public ItemStack createItem() {
    return null;
  }
  
  public boolean isItem(ItemStack itemStack) {
    if (itemStack.getType() != this.BOOK_MATERIAL)
      return false; 
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemStack.hasItemMeta())
      return false; 
    if (!itemMeta.hasDisplayName() || !itemMeta.hasLore())
      return false; 
    String displayName = itemMeta.getDisplayName();
    if (!displayName.startsWith(ChatColor.WHITE.toString()) || !displayName.contains(ChatColor.UNDERLINE.toString()))
      return false; 
    String enchantName = displayName.split(ChatColor.UNDERLINE.toString())[1].trim();
    return EnchantmentAPI.isRegistered(enchantName.substring(0, enchantName.lastIndexOf(' ')));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    return false;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    return false;
  }
  
  public void applyToItem(Player player, ItemStack itemStack, ItemStack cursor, InventoryClickEvent event) {
    if (itemStack == null || !MaterialUtil.isEquipment(itemStack))
      return; 
    InfusedEnchant enchant = (InfusedEnchant)getEnchant(cursor);
    if (enchant == null || !enchant.getMaterialList().hasMaterial(itemStack.getType())) {
      player.sendMessage(Enchants.prefix("&cThis enchantment cannot be applied on this item."));
      playSound(player, false);
      return;
    } 
    int level = getLevel(cursor);
    if (level <= 0 || level > enchant.getInfo().maxLevel()) {
      player.sendMessage(Enchants.prefix("&cThe level on this enchantment book is invalid."));
      playSound(player, false);
      return;
    } 
    String displayName = MaterialList.fromItem(itemStack).getDisplayName().toLowerCase();
    int slots = SlotCrystal.get().getSlots(itemStack);
    if (slots == 0) {
      player.sendMessage(Enchants.prefix(StringUtil.format("&cYour {0} {1} run out of enchantment slots. Use Slot Crystals to add more slots.", displayName, displayName.endsWith("s") ? "have" : "has")));
      playSound(player, false);
      return;
    } 
    event.setCancelled(true);
    EnchantResult enchantResult = tryEnchant(player, itemStack, cursor, enchant, level);
    boolean succeeded = (enchantResult == EnchantResult.SUCCESS);
    if (succeeded || enchantResult == EnchantResult.DESTROY) {
      if (succeeded) {
        ApplicableItemApplyEvent applyEvent = new ApplicableItemApplyEvent(player, this, cursor, itemStack);
        applyEvent.call();
      } 
      if (cursor.getAmount() > 1) {
        cursor.setAmount(cursor.getAmount() - 1);
        player.setItemOnCursor(cursor);
      } else {
        player.setItemOnCursor(null);
      } 
      player.updateInventory();
    } 
    playSound(player, succeeded);
    StatTrackerScroll.get().invalidate(itemStack);
  }
  
  public enum EnchantResult {
    SUCCESS, DESTROY, RETURN
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */