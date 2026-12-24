package org.infusedpvp.features.types.moneyshop.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.moneyshop.menu.MoneyShopMenu;

@CommandAlias("opshop|moneyshop")
public class ShopCommand extends BaseCommand {
    @Default
    public void onCommand(Player player) {
        new MoneyShopMenu().getInventory().open(player);
    }
}


