package org.infusedpvp.factionextras.feature.chunkbusterold.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.factionextras.feature.chunkbusterold.ChunkbusterFeature;


@CommandAlias("chunkbuster|givechunkbuster")
@CommandPermission("enforced.admin")
public class ChunkBusterCommand extends BaseCommand {

    private final ChunkbusterFeature feature;

    public ChunkBusterCommand(ChunkbusterFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onGive(CommandSender sender, OnlinePlayer targetPlayer, @Default("1") Integer amount) {
        ItemStack item = feature.getManager().getChunkBuster();
        item.setAmount(amount);
        Player target = targetPlayer.getPlayer();
        InvUtil.addItems(target, item);
        target.updateInventory();
        target.sendMessage(feature.prefix("You've received {0}x {1}&7!", amount, ItemNames.lookup(item)));
        sender.sendMessage(feature.prefix("You gave {0} {1}x {2}&7.", target.getName(), amount, ItemNames.lookup(item)));
    }
}
