package org.infusedpvp.factionextras.feature.chunkbuster;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("chunkbuster|givebuster")
@CommandPermission("command.chunkbuster")
public class ChunkBusterCommand extends BaseCommand {

    private final ChunkBusterFeature chunkBusterFeature;

    public ChunkBusterCommand(ChunkBusterFeature chunkBusterFeature) {
        this.chunkBusterFeature = chunkBusterFeature;
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(Player player) {
        player.sendMessage(StringUtil.color("&cUsage: /chunkbuster <player> (amount=1)"));
    }

    @Default
    @CommandCompletion("@players @nothing")
    public void onChunkBuster(CommandSender sender, OnlinePlayer targetPlayer, @Optional Integer toGive) {
        int amount = 1;
        if(toGive != null && toGive > 0)
            amount = toGive;

        Player target = targetPlayer.getPlayer();
        InvUtil.addItems(target, chunkBusterFeature.getChunkBuster(amount));
        target.updateInventory();

        sender.sendMessage(chunkBusterFeature.prefix("&aYou gave {0}x ChunkBuster to {1}.", amount, target.getName()));
        target.sendMessage(chunkBusterFeature.prefix("You have received {0}x ChunkBuster{1}.", amount, amount == 1 ? "" : "s"));
    }
}
