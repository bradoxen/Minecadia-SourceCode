package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import java.util.stream.IntStream;
import org.bukkit.EntityEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.souls.SoulGem;

@CommandAlias("splitsouls")
@CommandPermission("command.splitsouls")
public class SplitSoulsCommand extends BaseCommand {
  @Default
  public void onSplitSouls(Player player, @Default("2") Integer amountToSplit) {
    ItemStack itemStack = player.getItemInHand();
    if (!SoulGem.isSoulGem(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou must be holding a &6&lSoul Gem &cto use this command."));
      return;
    } 
    if (amountToSplit <= 0) {
      player.sendMessage(Enchants.prefix("&cUsage: /splitsouls <amount>"));
      return;
    } 
    int toSplit = Math.max(2, amountToSplit);
    if (toSplit > 10) {
      player.sendMessage(Enchants.prefix("&cYou can only split a &6&lSoul Gem &cinto a maximum of &c&n10&r&c separate gems."));
      return;
    } 
    int amount = SoulGem.getSoulAmount(itemStack);
    if (amount <= toSplit) {
      player.sendMessage(Enchants.prefix("&cYou must have more than {0} souls on a &4&lSoul Gem &cto split it into {0} separate gems.", toSplit));
      return;
    } 
    int splitAmount = amount / toSplit;
    int remainder = amount % toSplit;
    if (remainder > 0) {
      IntStream.range(1, toSplit - 1).forEach(i -> PlayerUtils.giveOrDropProtectedItem(player, SoulGem.getSoulGem(splitAmount), -1));
      PlayerUtils.giveOrDropProtectedItem(player, SoulGem.getSoulGem(splitAmount + remainder), -1);
    } else {
      IntStream.range(1, toSplit).forEach(i -> PlayerUtils.giveOrDropProtectedItem(player, SoulGem.getSoulGem(splitAmount), -1));
    } 
    player.getInventory().setItemInHand(SoulGem.getSoulGem(splitAmount));
    player.updateInventory();
    player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
    player.playEffect(EntityEffect.VILLAGER_HAPPY);
    player.sendMessage(Enchants.prefix("Your &4&lSoul Gem &7has been split into {0} separate gems.", toSplit));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */