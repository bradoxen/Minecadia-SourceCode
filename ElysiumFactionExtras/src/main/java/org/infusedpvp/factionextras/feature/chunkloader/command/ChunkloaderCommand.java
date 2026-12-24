package org.infusedpvp.factionextras.feature.chunkloader.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.factionextras.feature.chunkloader.ChunkLoaderFeature;

@CommandAlias("chunkloader")
@CommandPermission("enforced.admin")
public class ChunkloaderCommand extends BaseCommand {

    private final ChunkLoaderFeature feature;

    public ChunkloaderCommand(ChunkLoaderFeature feature) {
        this.feature = feature;
    }

    @Subcommand("give")
    @CommandCompletion("@players")
    public void onGive(CommandSender sender, OnlinePlayer target) {
        sender.sendMessage(feature.prefix("You have given {0} a chunkloader.", target.getPlayer().getName()));
        target.getPlayer().sendMessage(feature.prefix("You have been given a chunkloader."));
        InvUtil.addItems(target.getPlayer(), feature.getManager().buildChunkLoader());
    }
}
