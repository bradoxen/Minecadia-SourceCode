package org.infusedpvp.features.types.event.dtc;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.types.event.dtc.data.DestroyTheCore;

@CommandAlias("dtc|destroythecore")
public class DTCCommand extends BaseCommand {
    private final DTCFeature feature;

    public DTCCommand(DTCFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDTC(Player player) {
        DestroyTheCore destroyTheCore = this.feature.getCore();
        if (destroyTheCore != null) {
            player.sendMessage(this.feature.prefix("The {0} DTC &7is currently active in the &4&lWarZone &7and is at &a{1} &7blocks left&7.", destroyTheCore.getDisplayName(), destroyTheCore.getTimesToMine().get()));
        } else {
            player.sendMessage(this.feature.prefix("The next DTC will start in &f{0}&7.", TimeUnits.getTimeUntil(new Timestamp(this.feature.getNextCore()))));
        }
    }

    @Subcommand("create")
    @CommandPermission("command.dtc")
    public void onCreate(CommandSender sender, String name) {
        DestroyTheCore core = this.feature.getByName(name);
        if (core != null) {
            sender.sendMessage(this.feature.prefix("The DTC {0} &7already exists.", core.getDisplayName()));
            return;
        }
        core = new DestroyTheCore(name, ChatColor.GREEN);
        this.feature.getCores().put(name.toLowerCase(), core);
        sender.sendMessage(this.feature.prefix("Created DTC {0}&7.", core.getDisplayName()));
    }

    @Subcommand("start")
    @CommandPermission("command.dtc")
    @CommandCompletion("@cores")
    public void onStart(CommandSender sender, DestroyTheCore core) {
        if (this.feature.getCore() != null) {
            sender.sendMessage(this.feature.prefix("&cThere is already a DTC running."));
            return;
        }
        this.feature.setCore(new DestroyTheCore(core.getName(), core.getColor()).setBlockToMine(core.getToBreak()).setHologramLocation(core.getHoloLocation()));
        this.feature.getCore().start();
        this.feature.setNextCore(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L));
    }

    @Subcommand("setcolor")
    @CommandCompletion("@cores @chatColors")
    @CommandPermission("command.dtc")
    public void onSetColor(CommandSender sender, DestroyTheCore core, ChatColor color) {
        core.setColor(color);
        sender.sendMessage(this.feature.prefix("Set {0}&7's color to {1}{2}&7.", core.getDisplayName(), core.getColor(), core.getColor().name()));
    }

    @Subcommand("setblock")
    @CommandCompletion("@cores")
    @CommandPermission("command.dtc")
    public void onSetBlock(Player player, DestroyTheCore core) {
        Block block = player.getTargetBlock((HashSet<Byte>) null, 5);
        if (block.getType() != Material.OBSIDIAN) {
            player.sendMessage(this.feature.prefix("&cYou need to face towards a valid block. (Obsidian)"));
            return;
        }
        core.setToBreak(block);
        core.setHoloLocation(block.getLocation().clone().add(0.5D, 3.0D, 0.5D));
        player.sendMessage(this.feature.prefix("Set {0}&7's block location to {1}.", core.getDisplayName(), LocUtil.serializeLocation(block.getLocation())));
    }

    @Subcommand("remove")
    @CommandCompletion("@cores")
    @CommandPermission("command.dtc")
    public void onRemove(Player player, DestroyTheCore core) {
        this.feature.getCores().remove(core.getName().toLowerCase());
        player.sendMessage(this.feature.prefix("You have removed the {0} &7DTC.", core.getDisplayName()));
    }

    @Subcommand("stop")
    @CommandPermission("command.dtc")
    public void onStop(CommandSender sender) {
        if (this.feature.getCore() == null) {
            sender.sendMessage(this.feature.prefix("&cThere is no DTC running."));
            return;
        }
        this.feature.getCore().end();
        this.feature.setCore(null);
        this.feature.setNextCore(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L));
    }

    @Subcommand("setbroken")
    @CommandPermission("command.dtc")
    public void onSetPercentage(CommandSender sender, Integer percentage) {
        if (this.feature.getCore() == null) {
            sender.sendMessage(this.feature.prefix("&cThere is no DTC running."));
            return;
        }
        this.feature.getCore().getTimesToMine().set(percentage);
    }
}


 