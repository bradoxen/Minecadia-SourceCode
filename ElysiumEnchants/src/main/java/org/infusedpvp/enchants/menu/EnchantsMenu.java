package org.infusedpvp.enchants.menu;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.pouch.EnchantPouch;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.SetExpFix;
import org.infusedpvp.enchants.util.WoolUtil;

public class EnchantsMenu implements InventoryProvider {
  public EnchantsMenu() {
    this.rarityList = Arrays.stream(Rarity.values()).filter(rarity -> (rarity != Rarity.HEROIC && rarity != Rarity.CURSED)).sorted().collect(Collectors.toList());
  }
  
  private static final SmartInventory inventory = SmartInventory.builder().title(StringUtil.color("&8Enchanter")).size(3, 9).id(UUID.randomUUID().toString()).provider(new EnchantsMenu()).build();
  
  private final List<Rarity> rarityList;
  
  public static SmartInventory getInventory() {
    return inventory;
  }
  
  public void init(Player player, InventoryContents contents) {
    contents.fillBorders(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(7)));
    for (Rarity rarity : this.rarityList) {
      ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).name("&8» " + rarity.getDisplayName() + " &7Rune Pouch &8«");
      builder.durability((short)WoolUtil.convertChatColorToWoolData(rarity.getColor()));
      builder.lore("", "&fClick me to buy a " +

            rarity.getDisplayName(), "&fRune Pouch. Rune Pouches hold", "&frandom enchants from the rarity", "&fthat belongs to it.", "", "&d&lCOST &f" +

            rarity.getEnchantCost() + " XP", "");
      contents.set(rarity.getSlotPosition(), ClickableItem.of(builder, event -> {
              int price = rarity.getEnchantCost();
              if (SetExpFix.getTotalExperience(player) < price) {
                player.sendMessage(Enchants.prefix("You need &c{0} XP &7to buy this enchant book pouch. ({1} XP needed)", price, price - SetExpFix.getTotalExperience(player)));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                return;
              } 
              SetExpFix.setTotalExperience(player, SetExpFix.getTotalExperience(player) - price);
              player.playSound(player.getLocation(), Sound.VILLAGER_YES, 1.0F, 1.0F);
              player.playSound(player.getLocation(), Sound.ORB_PICKUP, 0.5F, 0.5F);
              PlayerUtils.giveOrDropProtectedItem(player, EnchantPouch.getEnchantPouch(rarity), 30);
            }));
      ItemBuilder soulGem = new ItemBuilder(SoulGem.getSoulGem(1000));
      soulGem.lore("", "&d&lCOST &f15,000 XP", "");
      contents.set(16, ClickableItem.of(soulGem, event -> {
              int price = 15000;
              if (SetExpFix.getTotalExperience(player) < price) {
                player.sendMessage(Enchants.prefix("You need &c{0} XP &7to buy this soul gem. ({1} XP needed)", price, price - SetExpFix.getTotalExperience(player)));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                return;
              } 
              SetExpFix.setTotalExperience(player, SetExpFix.getTotalExperience(player) - price);
              player.playSound(player.getLocation(), Sound.VILLAGER_YES, 1.0F, 1.0F);
              player.playSound(player.getLocation(), Sound.ORB_PICKUP, 0.5F, 0.5F);
              PlayerUtils.giveOrDropProtectedItem(player, SoulGem.getSoulGem(1000), 30);
            }));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */