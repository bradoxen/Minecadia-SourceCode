package org.infusedpvp.features.types.gifts.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.util.List;

import org.bukkit.entity.Player;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.menus.CollectionMenu;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;

@CommandAlias("gifts")
public class GiftsCommand extends BaseCommand {
    @Default
    public void onDefault(Player player) {
        List<CollectionItem> items = BinPlugin.getInstance().getBinManager().getFromType(player, CollectionType.GIFT);
        new CollectionMenu(player, CollectionType.GIFT, items).getInventory().open(player);
    }
}


