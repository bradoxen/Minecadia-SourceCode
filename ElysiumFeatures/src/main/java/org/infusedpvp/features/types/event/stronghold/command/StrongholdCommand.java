package org.infusedpvp.features.types.event.stronghold.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

@CommandAlias("stronghold")
public class StrongholdCommand extends BaseCommand {
    private final StrongholdFeature strongholdSystem;

    public StrongholdCommand(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
    }

    @Default
    @HelpCommand
    public void onOutpost(CommandSender sender) {
        if (!sender.isOp()) {
            if (sender instanceof Player)
                Bukkit.dispatchCommand(sender, "strongholds");
            return;
        }
        sender.sendMessage(this.strongholdSystem.prefix("&cUsage: /stronghold <reset;setpercentage;sethologramloc> <outpost> (percentage)"));
    }

    @Subcommand("reset")
    @CommandCompletion("@strongholds")
    @CommandPermission("infused.admin")
    public void onReset(CommandSender sender, Stronghold stronghold) {
        stronghold.setController(null, true);
        stronghold.getPlayers().clear();
        stronghold.getAttacking().clear();
        stronghold.setPercentage(0.0D);
        sender.sendMessage(this.strongholdSystem.prefix("The {0} Stronghold &7is now reset.", stronghold.getDisplayName()));
    }

    @Subcommand("setpercentage")
    @CommandCompletion("@strongholds")
    @CommandPermission("infused.admin")
    public void onSetPercentage(CommandSender sender, Stronghold stronghold, double percentage) {
        stronghold.setPercentage(percentage);
        sender.sendMessage(this.strongholdSystem.prefix("The {0} Stronghold &7is now at {1}%&7.", stronghold.getDisplayName(), String.format("%.2f", percentage)));
    }

    @Subcommand("sethologramloc")
    @CommandCompletion("@strongholds")
    @CommandPermission("infused.admin")
    public void onSetPercentage(Player player, Stronghold stronghold) {
        stronghold.setHologramLoc(player.getLocation());
        stronghold.updateHologram();
        stronghold.getHologram().teleport(player.getLocation());
        player.sendMessage(this.strongholdSystem.prefix("The {0} Stronghold&7 Hologram Location &7is now at your position.", stronghold.getDisplayName()));
    }
}


 