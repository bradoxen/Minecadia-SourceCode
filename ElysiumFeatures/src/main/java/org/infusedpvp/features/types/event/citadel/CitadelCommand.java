package org.infusedpvp.features.types.event.citadel;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;
import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.types.event.citadel.data.Citadel;

@CommandAlias("citadel")
public class CitadelCommand extends BaseCommand {
    private final CitadelFeature citadelFeature;

    @ConstructorProperties({"citadelFeature"})
    public CitadelCommand(CitadelFeature citadelFeature) {
        this.citadelFeature = citadelFeature;
    }

    @Default
    public void onKoth(Player player) {
        Citadel citadel = this.citadelFeature.getCitadel();
        if (citadel != null) {
            player.sendMessage(this.citadelFeature.prefix("The {0} Citadel &7is currently active in the &d&lWarp End &7and is at &a{1}%&7.", citadel.getDisplayName(), String.format("%.2f", citadel.getPercentage().get())));
        } else {
            player.sendMessage(this.citadelFeature.prefix("The next Citadel will start in &f{0}&7.", TimeUnits.getTimeUntil(new Timestamp(this.citadelFeature.getCitadelFile().getLong("nextRunTime")))));
        }
    }

    @Subcommand("start")
    @CommandPermission("commands.citadel")
    @CommandCompletion("@citadels")
    public void onStart(CommandSender sender, Citadel citadel) {
        if (this.citadelFeature.getCitadel() != null) {
            sender.sendMessage(this.citadelFeature.prefix("&cThere is already a citadel running."));
            return;
        }
        this.citadelFeature.setCitadel(new Citadel(citadel.getName(), citadel.getColor()).setHologramLocation(citadel.getHologramLocation()));
        this.citadelFeature.getCitadel().start();
    }

    @Subcommand("stop")
    @CommandPermission("commands.citadel")
    public void onStop(CommandSender sender) {
        if (this.citadelFeature.getCitadel() == null) {
            sender.sendMessage(this.citadelFeature.prefix("&cThere is no citadel running."));
            return;
        }
        this.citadelFeature.getCitadel().end();
        this.citadelFeature.setCitadel(null);
    }

    @Subcommand("setpercentage")
    @CommandPermission("commands.citadel")
    public void onSetPercentage(CommandSender sender, Double percentage) {
        if (this.citadelFeature.getCitadel() == null) {
            sender.sendMessage(this.citadelFeature.prefix("&cThere is no citadel running."));
            return;
        }
        this.citadelFeature.getCitadel().getPercentage().set(percentage);
    }

    @Subcommand("reset")
    @CommandPermission("commands.citadel")
    public void onReset(CommandSender sender) {
        if (this.citadelFeature.getCitadel() == null) {
            sender.sendMessage(this.citadelFeature.prefix("&cThere is no citadel running."));
            return;
        }
        Citadel citadel = this.citadelFeature.getCitadel();
        citadel.setCapper(null);
        citadel.getPercentage().set(0.0D);
    }

    @Subcommand("create")
    @CommandPermission("commands.citadel")
    public void onCreate(CommandSender sender, String name) {
        Citadel citadel = this.citadelFeature.getByName(name);
        if (citadel != null) {
            sender.sendMessage(this.citadelFeature.prefix("The Citadel {0} &7already exists.", citadel.getDisplayName()));
            return;
        }
        citadel = new Citadel(name, ChatColor.GREEN);
        this.citadelFeature.getCitadels().put(name.toLowerCase(), citadel);
        sender.sendMessage(this.citadelFeature.prefix("Created Citadel {0}&7.", citadel.getDisplayName()));
    }

    @Subcommand("setcolor")
    @CommandPermission("commands.citadel")
    @CommandCompletion("@citadels @chatColors")
    public void onSetColor(CommandSender sender, Citadel citadel, ChatColor color) {
        citadel.setColor(color);
        sender.sendMessage(this.citadelFeature.prefix("Set {0}&7's color to {1}{2}&7.", citadel.getDisplayName(), citadel.getColor(), citadel.getColor().name()));
    }

    @Subcommand("sethologram")
    @CommandPermission("commands.citadel")
    @CommandCompletion("@citadels")
    public void onSetHologram(Player player, Citadel citadel) {
        Location location = player.getLocation();
        location.setX(location.getBlockX() + 0.5D);
        location.setZ(location.getBlockZ() + 0.5D);
        citadel.setHologramLocation(location);
        player.sendMessage(this.citadelFeature.prefix("Set {0}&7's hologram location to {1}.", citadel.getDisplayName(), LocUtil.serializeLocation(location)));
    }

    @Subcommand("toggle")
    @CommandPermission("commands.citadel")
    @CommandCompletion("@citadels @chatColors")
    public void onToggle(CommandSender sender, Citadel citadel) {
        citadel.setEnabled(!citadel.isEnabled());
        sender.sendMessage(this.citadelFeature.prefix("Set {0}&7's state to {1}&7.", citadel.getDisplayName(), citadel.isEnabled() ? "&aenabled" : "&cdisabled"));
    }

    public static String getTimeRemaining(long nextRunTime) {
        long currentTime = System.currentTimeMillis();
        long timeRemainingMillis = nextRunTime - currentTime;
        if (timeRemainingMillis <= 0L)
            return "&a&lACTIVE";
        long days = TimeUnit.MILLISECONDS.toDays(timeRemainingMillis);
        long hours = TimeUnit.MILLISECONDS.toHours(timeRemainingMillis) % 24L;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeRemainingMillis) % 60L;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeRemainingMillis) % 60L;
        return String.format("%d day%s %d hour%s %d minute%s %d second%s", days,
                pluralize(days), hours,
                pluralize(hours), minutes,
                pluralize(minutes), seconds,
                pluralize(seconds));
    }

    private static String pluralize(long value) {
        return (value == 1L) ? "" : "s";
    }
}


 