package org.infusedpvp.features.types.reboot;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import com.massivecraft.factions.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

@CommandAlias("rebootstart|restartstart")
public class RebootCommand extends BaseCommand {

    @Default
    @CommandPermission("infused.admin")
    public void onDefault(CommandSender sender) {
        Bukkit.getOnlinePlayers().forEach(player -> {
            player.sendMessage("");
            player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 60 seconds"));
            player.sendMessage("");

            player.sendTitle(new Title(StringUtil.color("&4&lServer Reboot"), StringUtil.color("&7The server will be rebooting in 60 seconds"), 10, 40, 10));
        });

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage("");
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 30 seconds"));
                player.sendMessage("");

                player.sendTitle(new Title(StringUtil.color("&4&lServer Reboot"), StringUtil.color("&7The server will be rebooting in 30 seconds"), 10, 40, 10));
            });
        }, 30 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage("");
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 15 seconds"));
                player.sendMessage("");

                player.sendTitle(new Title(StringUtil.color("&4&lServer Reboot"), StringUtil.color("&7The server will be rebooting in 15 seconds"), 10, 40, 10));
            });
        }, 45 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage("");
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 5 seconds"));
                player.sendMessage("");
                player.sendTitle(new Title(StringUtil.color("&4&lServer Reboot"), StringUtil.color("&7The server will be rebooting in 5 seconds"), 10, 40, 10));
            });
        }, 55 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 3 seconds"));
            });
        }, 57 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 2 seconds"));
            });
        }, 58 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                player.sendMessage(CC.translate("&4&lServer Reboot &8➼ &7The server will be rebooting in 1 seconds"));
            });
        }, 59 * 20L);

        Bukkit.getScheduler().runTaskLater(FeaturesPlugin.getInstance(), () -> {
            Bukkit.getServer().shutdown();
        }, 60 * 20L);

    }
}