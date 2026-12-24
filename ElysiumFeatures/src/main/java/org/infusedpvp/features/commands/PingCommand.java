package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;

@CommandAlias("ping")
@CommandPermission("command.ping")
public class PingCommand extends BaseCommand {
    @Default
    @CommandCompletion("@players")
    public void onPing(Player player, @Optional OnlinePlayer target) {
        if (target == null) {
            player.sendMessage(StringUtil.colorFormat("&6&l[!] &7Your ping: {0}ms", (((CraftPlayer) player).getHandle()).ping));
        } else {
            Player targetPlayer = target.getPlayer();
            player.sendMessage(StringUtil.colorFormat("&6&l[!] &7{0}&7's ping: {1}ms", targetPlayer.getDisplayName(), (((CraftPlayer) targetPlayer).getHandle()).ping));
        }
    }
}


 