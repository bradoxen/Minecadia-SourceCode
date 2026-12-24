package org.infusedpvp.enchants.item.souls;

import com.infusedpvp.commons.nbt.NBTItem;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerCooldownMap;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.event.SoulGemActivateEvent;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.outpost.OutpostFeature;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;

public class SoulGem {
  private static final PlayerCooldownMap soulTrap = new PlayerCooldownMap("soulTrap");
  
  public static Material getBookMaterial() {
    return BOOK_MATERIAL;
  }
  
  public static PlayerCooldownMap getSoulTrap() {
    return soulTrap;
  }
  
  private static final Material BOOK_MATERIAL = Material.EMERALD;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &6&lSoul Gem [{0}{1}&6&l] &8«");
  
  public static ItemStack getSoulGem(int amount) {
    ItemBuilder itemBuilder = new ItemBuilder(BOOK_MATERIAL).name(StringUtil.format(ITEM_NAME, getColor(amount), amount)).lore("", "&fUse this gem to go into &e&lSoul mode.", "&fWhile in Soul Mode, all your &f&nactive", "&dSoul&f enchants will start proc-ing.", "&fThe amount of souls will drain as", "&fenchants proc successfully.", "", "&7Use &6&n/withdrawsouls&7 with this item", "&7to split souls off of it.", "",
            "&7&oPlace me on another &6&lSoul Gem&7 to", "&7&ocombine the amount of Souls.", "");
    NBTItem item = new NBTItem(itemBuilder);
    item.setString("randomId", UUID.randomUUID().toString());
    return item.getItem();
  }
  
  public static boolean updateSoulGem(Player player, int amount, boolean message) {
    return updateSoulGem(player, amount, message, null);
  }
  
  public static boolean isSoulGem(ItemStack itemStack) {
    if (itemStack == null)
      return false; 
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemStack.getType() == BOOK_MATERIAL && 
      itemMeta.hasDisplayName() && 
      itemMeta.getDisplayName().contains("Soul Gem") && 
      itemMeta.hasLore() && (
      itemMeta.getLore().get(0).isEmpty() || itemMeta.getLore().get(0).endsWith("While in Soul Mode, all your active")));
  }
  
  public static int getSoulAmount(ItemStack itemStack) {
    try {
      return StringUtil.stringToInt(StringUtil.strip(itemStack.getItemMeta().getDisplayName()));
    } catch (Exception ex) {
      return -1;
    } 
  }
  
  public static boolean updateSoulGem(Player player, int amount, boolean message, String action) {
    if (isTrapped(player))
      return false; 
    int slot = getSoulGemSlot(player);
    if (slot == -1)
      return false; 
    ItemStack soulGemItem = player.getInventory().getContents()[slot];

    int oldAmount = getSoulAmount(soulGemItem);
    if (oldAmount <= 0)
      return false;

    OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
    if (outpostFeature.isControlling(player, "PvP"))
      amount = (int)(amount * 0.75D);

    if (player.hasMetadata("soulOpener"))
      amount = 0;

    int newAmount = oldAmount - amount;
    if (newAmount <= 0) {
      player.getInventory().setItem(slot, null);
      if (message)
        player.sendMessage(Enchants.prefix("You have run out of Souls on your &4&lSoul Gem &7so you have been taken out of &5&lSoul Mode&7.")); 
    } else {
      player.getInventory().setItem(slot, getSoulGem(newAmount));
      if (message)
        player.sendMessage(Enchants.prefix("You just used {0}{1} &7souls{2}.", getColor(amount), amount, (action != null) ? (" for " + action) : "")); 
    } 
    player.updateInventory();
    return (newAmount > 0);
  }
  
  public static int getSoulGemSlot(Player player) {
    ItemStack[] contents = player.getInventory().getContents();

    for (int i = 0; i < contents.length; i++) {
      ItemStack itemStack = contents[i];
      if (isSoulGem(itemStack))
        return i; 
    } 
    return -1;
  }
  
  public static void toggleSoulMode(Player player, boolean message) {
    if (isSoulMode(player)) {
      player.removeMetadata("soulMode", Enchants.getInstance());
    } else {
      player.setMetadata("soulMode", new FixedMetadataValue(Enchants.getInstance(), true));
    } 
    if (message)
      if (isSoulMode(player)) {
        SoulGemActivateEvent event = new SoulGemActivateEvent(player, player.getItemInHand());
        event.call();

        if (event.isCancelled())
          return;

        player.sendMessage(Enchants.prefix("You have &aenabled &5&lSoul Mode&7. &7Your &dactive&7 Soul enchants will now proc."));
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
        player.playEffect(EntityEffect.VILLAGER_HAPPY);
      } else {
        player.sendMessage(Enchants.prefix("You have &cdisabled &5&lSoul Mode&7. &7Your &dactive&7 Soul enchants will no longer proc."));
        player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 0.9F);
        player.playEffect(EntityEffect.VILLAGER_ANGRY);
      }  
  }
  
  public static boolean isSoulMode(Player player) {
    return (!isTrapped(player) && player.hasMetadata("soulMode"));
  }
  
  public static boolean isTrapped(Player player) {
    return soulTrap.isOnCooldown(player, "soulTrap");
  }
  
  public static ChatColor getColor(int amount) {
    if (amount >= 20000)
      return ChatColor.DARK_PURPLE; 
    if (amount >= 5000)
      return ChatColor.DARK_RED; 
    if (amount >= 1000)
      return ChatColor.RED; 
    if (amount >= 500)
      return ChatColor.BLUE; 
    return ChatColor.GREEN;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */