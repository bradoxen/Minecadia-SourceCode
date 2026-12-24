package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;

@CommandAlias("foundersitems|founderitems")
public class FounderItemsCommand extends BaseCommand {

    @Getter
    private static final List<ItemStack> founders = new ArrayList<>();

    @Default
    public void onDefault(Player player) {
        show(player);
    }

    private void show(Player player) {
        ChestMenu menu = new ChestMenu("All Founder Items", 1);
        for (ItemStack itemStack : founders)
            menu.addButton(itemStack);

        menu.buildInventory();
        menu.show(player);
    }
}


