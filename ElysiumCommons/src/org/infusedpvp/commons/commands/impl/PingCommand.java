
package org.infusedpvp.commons.commands.impl;

import com.infusedpvp.commons.acf.BaseCommand;
import com.infusedpvp.commons.acf.annotation.CommandAlias;
import com.infusedpvp.commons.acf.annotation.CommandCompletion;
import com.infusedpvp.commons.acf.annotation.CommandPermission;
import com.infusedpvp.commons.acf.annotation.Default;
import com.infusedpvp.commons.acf.annotation.Optional;
import com.infusedpvp.commons.acf.bukkit.contexts.OnlinePlayer;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;

@CommandAlias("ping")
@CommandPermission("command.ping")
public class PingCommand extends BaseCommand {
    public PingCommand() {
    }

    @Default
    @CommandCompletion("@players")
    public void onPing(Player player, @Optional OnlinePlayer target) {
        if (target == null) {
            player.sendMessage(CommonsPlugin.prefix("Your ping: {0}ms", new Object[]{((CraftPlayer)player).getHandle().ping}));
        } else {
            Player targetPlayer = target.getPlayer();
            player.sendMessage(CommonsPlugin.prefix("{0}&7's ping: {1}ms", new Object[]{targetPlayer.getDisplayName(), ((CraftPlayer)targetPlayer).getHandle().ping}));
        }

    }
}
