package org.infusedpvp.lootbags.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.battle.BattleInfo;
import org.infusedpvp.lootbags.battle.BattleManager;
import org.infusedpvp.lootbags.battle.BattleQueueMenu;
import org.infusedpvp.lootbags.menus.hype.HypeBoxListMenu;
import org.infusedpvp.lootbags.utils.DropUtils;

@CommandAlias("hypebox|hypeboxes|hype")
public class HypeBoxCommand extends BaseCommand {
  @Default
  public void onDefault(Player player) {
    HypeBoxListMenu.getInventory().open(player);
  }
  
//  @Subcommand("battle")
//  public void onBattle(Player player) {
//    BattleQueueMenu.getInventory().open(player);
//  }
  
//  @Subcommand("removebattle")
//  public void onRemove(Player player) {
//    BattleManager battleManager = LootBagPlugin.getInstance().getBattleManager();
//    BattleInfo battleInfo = null;
//    for (BattleInfo battleLoop : battleManager.getActiveBattles()) {
//      if (battleLoop.getPlayerOne().getPlayer().getName().equals(player.getName()) && battleLoop.getPlayerTwo() == null && !battleLoop.isActive())
//        battleInfo = battleLoop;
//    }
//    if (battleInfo == null) {
//      player.sendMessage(LootBagPlugin.hypePrefix("&cYou could not cancel your Hype Box battle, maybe it is running."));
//      return;
//    }
//    ItemStack itemStack = battleInfo.getLootBag().getLootBag();
//    itemStack.setAmount(battleInfo.getCount());
//    DropUtils.giveOrDropProtectedItem(player, itemStack);
//    battleManager.getActiveBattles().remove(battleInfo);
//  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */