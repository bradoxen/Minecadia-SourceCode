package org.infusedpvp.features.types.event.koth;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;
import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.types.event.koth.data.Koth;
import org.infusedpvp.features.types.event.koth.warp.WarpKoth;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("koth")
public class KothCommand extends BaseCommand {
    private final KothFeature kothFeature;

    @ConstructorProperties({"kothFeature"})
    public KothCommand(KothFeature kothFeature) {
        this.kothFeature = kothFeature;
    }

    @Default
    public void onKoth(Player player) {
        Koth koth = this.kothFeature.getKoth();
        if (koth != null) {
            player.sendMessage(this.kothFeature.prefix("The {0} KOTH &7is currently active in the &4&lWarZone &7and is at &a{1}%&7.", koth.getDisplayName(), String.format("%.2f", koth.getPercentage().get())));
        } else {
            player.sendMessage(this.kothFeature.prefix("The next KOTH will start in &f{0}&7.", TimeUnits.getTimeUntil(new Timestamp(this.kothFeature.getNextKoth()))));
        }
    }

    @Subcommand("start")
    @CommandPermission("command.koth.start")
    @CommandCompletion("@koths")
    public void onStart(CommandSender sender, Koth koth) {
        if (this.kothFeature.getKoth() != null) {
            sender.sendMessage(this.kothFeature.prefix("&cThere is already a koth running."));
            return;
        }

        this.kothFeature.setKoth(new Koth(koth.getName(), koth.getColor()).setHologramLocation(koth.getHologramLocation()));
        this.kothFeature.getKoth().start();
        this.kothFeature.setNextKoth(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30L));
    }

    @Subcommand("startwarp")
    @CommandPermission("command.koth")
    @CommandCompletion("@koths")
    public void onStartWarp(CommandSender sender) {
        Koth koth = this.kothFeature.getByName("warp");

        if (koth != null) {
            this.kothFeature.setKoth(koth);
            koth.start();
        }
    }

    @Subcommand("stop")
    @CommandPermission("command.koth")
    public void onStop(CommandSender sender) {
        if (this.kothFeature.getKoth() == null) {
            sender.sendMessage(this.kothFeature.prefix("&cThere is no koth running."));
            return;
        }

        if(this.kothFeature.getKoth() instanceof WarpKoth) {
            Bukkit.getOnlinePlayers().forEach(player -> ModulesPlugin.getInstance().getScoreboardManager().removeBoard(player.getUniqueId(), ModulesPlugin.getInstance().getScoreboardManager().getByName("WARP_KOTH_SCOREBOARD")));
        }

        this.kothFeature.getKoth().end();
        this.kothFeature.setKoth(null);
        this.kothFeature.setNextKoth(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(3L));
    }

    @Subcommand("setpercentage")
    @CommandPermission("command.koth")
    public void onSetPercentage(CommandSender sender, Double percentage) {
        if (this.kothFeature.getKoth() == null) {
            sender.sendMessage(this.kothFeature.prefix("&cThere is no koth running."));
            return;
        }
        this.kothFeature.getKoth().getPercentage().set(percentage);
    }

    @Subcommand("reset")
    @CommandPermission("command.koth")
    public void onReset(CommandSender sender) {
        if (this.kothFeature.getKoth() == null) {
            sender.sendMessage(this.kothFeature.prefix("&cThere is no koth running."));
            return;
        }
        Koth koth = this.kothFeature.getKoth();
        koth.setCapper(null);
        koth.getPercentage().set(0.0D);
    }

    @Subcommand("create")
    @CommandPermission("command.koth")
    public void onCreate(CommandSender sender, String name) {
        Koth koth = this.kothFeature.getByName(name);
        if (koth != null) {
            sender.sendMessage(this.kothFeature.prefix("The KOTH {0} &7already exists.", koth.getDisplayName()));
            return;
        }
        koth = new Koth(name, ChatColor.GREEN);
        this.kothFeature.getKoths().put(name.toLowerCase(), koth);
        sender.sendMessage(this.kothFeature.prefix("Created KOTH {0}&7.", koth.getDisplayName()));
    }

    @Subcommand("setcolor")
    @CommandPermission("command.koth")
    @CommandCompletion("@koths @chatColors")
    public void onSetColor(CommandSender sender, Koth koth, ChatColor color) {
        koth.setColor(color);
        sender.sendMessage(this.kothFeature.prefix("Set {0}&7's color to {1}{2}&7.", koth.getDisplayName(), koth.getColor(), koth.getColor().name()));
    }

    @Subcommand("sethologram")
    @CommandPermission("command.koth")
    @CommandCompletion("@koths")
    public void onSetHologram(Player player, Koth koth) {
        Location location = player.getLocation();
        location.setX(location.getBlockX() + 0.5D);
        location.setZ(location.getBlockZ() + 0.5D);
        koth.setHologramLocation(location);
        player.sendMessage(this.kothFeature.prefix("Set {0}&7's hologram location to {1}.", koth.getDisplayName(), LocUtil.serializeLocation(location)));
    }

    @Subcommand("toggle")
    @CommandPermission("command.koth")
    @CommandCompletion("@koths @chatColors")
    public void onToggle(CommandSender sender, Koth koth) {
        koth.setEnabled(!koth.isEnabled());
        sender.sendMessage(this.kothFeature.prefix("Set {0}&7's state to {1}&7.", koth.getDisplayName(), koth.isEnabled() ? "&aenabled" : "&cdisabled"));
    }
}


