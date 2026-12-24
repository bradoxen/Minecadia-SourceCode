package org.infusedpvp.features.types.blockedcmds;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;

@CommandPermission("infused.admin")
@CommandAlias("blockedcommands|blockedcommand")
public class BlockedCommandsCommand extends BaseCommand {
    public BlockedCommandsFeature feature;

    public BlockedCommandsCommand(BlockedCommandsFeature feature) {
        this.feature = feature;
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.feature.prefix("&cUsage: /blockedcommands <add;remove;list> (command)"));
    }

    @Subcommand("add")
    public void onAdd(CommandSender sender, String command) {
        if (!this.feature.addCommand(command = command.toLowerCase())) {
            sender.sendMessage(this.feature.prefix("&cThe command '/{0}' is already blocked.", command));
            return;
        }
        sender.sendMessage(this.feature.prefix("Successfully added '/{0}' to the blocked commands list.", command));
    }

    @Subcommand("remove")
    @CommandCompletion("@blockedCommands")
    public void onRemove(CommandSender sender, String command) {
        if (!this.feature.removeCommand(command = command.toLowerCase())) {
            sender.sendMessage(this.feature.prefix("&cThe command '/{0}' is not blocked.", command));
            return;
        }
        sender.sendMessage(this.feature.prefix("Successfully removed '/{0}' from the blocked commands list.", command));
    }

    @Subcommand("list")
    public void onList(CommandSender sender) {
        if (this.feature.getBlockedCommands().isEmpty()) {
            sender.sendMessage(this.feature.prefix("&cThere are currently no blocked commands."));
            return;
        }
        sender.sendMessage(this.feature.prefix("The following are the list of blocked commands:"));
        sender.sendMessage(this.feature.prefix(String.join(", ", this.feature.getBlockedCommands())));
    }
}


