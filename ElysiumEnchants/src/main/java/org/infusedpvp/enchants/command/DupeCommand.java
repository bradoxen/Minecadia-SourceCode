package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.ItemNames;

@CommandAlias("dupe")
public class DupeCommand extends BaseCommand {
  @Default
  public void onDupe(Player player) {
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() == Material.AIR) {
      player.sendMessage(Enchants.prefix("&cYou must be holding an item to use this command."));
      return;
    } 
    if (!EnchantBook.get().isItem(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis command can only be used on enchant books."));
      return;
    } 
    EnchantType enchantType = EnchantType.fromName(EnchantBook.get().getEnchant(itemStack).name());
    if (enchantType == null)
      return; 
    Rarity rarity = enchantType.getRarity();
    if (rarity == Rarity.HEROIC || rarity == Rarity.CURSED || rarity == Rarity.SOUL) {
      player.sendMessage(Enchants.prefix("&cYou cannot dupe {0} &citems.", rarity.getDisplayName()));
      return;
    } 
    int level = EnchantBook.get().getLevel(itemStack);
    if (level > enchantType.getEnchant().getInfo().maxLevel()) {
      player.sendMessage(Enchants.prefix("&CYou cannot dupe this rune because of it is above maxed level!"));
      return;
    } 
    itemStack.setAmount(64);
    player.setItemInHand(itemStack);
    player.updateInventory();
    player.sendMessage(Enchants.prefix("Your {0}&r&7 has been duped to its max stack size. ({1})", ItemNames.lookup(itemStack), itemStack.getMaxStackSize()));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */