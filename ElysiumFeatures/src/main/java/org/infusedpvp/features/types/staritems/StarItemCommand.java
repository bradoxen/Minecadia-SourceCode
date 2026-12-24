package org.infusedpvp.features.types.staritems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.util.stream.Collectors;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.data.impl.helmet.TravelerGogglesStarItem;
import org.infusedpvp.features.types.staritems.task.NitroParticleTask;

@CommandAlias("staritem")
@CommandPermission("infused.admin")
public class StarItemCommand extends BaseCommand {
    private final StarItemFeature feature;

    public StarItemCommand(StarItemFeature feature) {
        this.feature = feature;
    }

    @HelpCommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.feature.prefix("&cUsage: /staritem <give;list> <item> <player>"));
    }

    @Subcommand("list")
    public void onList(Player player) {
        player.sendMessage(this.feature.prefix("&7Available Star Items"));
        player.sendMessage(this.feature.getManager().getCurrentItems().stream().map(StarItem::getName).collect(Collectors.joining(", ")));
    }

    @Subcommand("testnitroparticles")
    public void onTest(Player player) {
        new NitroParticleTask(player).runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 0L, 5L);
        player.sendMessage(this.feature.prefix("Started nitro ability."));
    }

    @Subcommand("testtrav")
    public void onTestTrav(Player player) {
        TravelerGogglesStarItem.onSpellCast(player);
        player.sendMessage(this.feature.prefix("Started nitro ability."));
    }

    @Subcommand("give")
    @CommandCompletion("@staritems @players")
    public void onGive(CommandSender sender, StarItem item, OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        target.getInventory().addItem(item.getStarItemAsItem());
        target.sendMessage(this.feature.prefix("&7You've received the {0} &7Star Item&7!", item.getDisplayName()));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("&7You've given {0} the {1} &7Star Item&7!", target.getName(), item.getDisplayName()));
    }
}


 