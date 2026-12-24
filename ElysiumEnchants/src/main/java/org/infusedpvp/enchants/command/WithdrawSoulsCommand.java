package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.souls.SoulGem;

@CommandAlias("withdrawsouls")
@CommandPermission("command.withdrawsouls")
public class WithdrawSoulsCommand extends BaseCommand {
  @Default
  public void onWithdrawSouls(Player player, Integer amount) {
    ItemStack itemStack = player.getItemInHand();
    if (!SoulGem.isSoulGem(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou must be holding a &4&lSoul Gem &cto use this command."));
      return;
    } 
    if (amount < 0) {
      player.sendMessage(Enchants.prefix("&cThe amount '{0}' is an invalid amount.", amount));
      return;
    } 
    int currentAmount = SoulGem.getSoulAmount(itemStack);
    if (amount >= currentAmount) {
      player.sendMessage(Enchants.prefix("&cYou must enter an amount less than the current amount of souls on your &4&lSoul Gem&c. ({0})", currentAmount));
      return;
    } 
    player.setItemInHand(SoulGem.getSoulGem(currentAmount - amount));
    PlayerUtils.giveOrDropProtectedItem(player, SoulGem.getSoulGem(amount), -1);
    player.updateInventory();
    player.sendMessage(Enchants.prefix("You have withdrawn {0}{1} &7souls from your &4&lSoul Gem&7.", SoulGem.getColor(amount), amount));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */