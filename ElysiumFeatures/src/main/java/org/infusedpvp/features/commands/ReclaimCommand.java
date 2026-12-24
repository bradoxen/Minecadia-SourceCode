package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.reclaim.ReclaimFile;

@CommandAlias("reclaim")
@CommandPermission("command.reclaim")
public class ReclaimCommand extends BaseCommand {
    private final ReclaimFile file;

    public ReclaimCommand() {
        (this.file = FeaturesPlugin.getInstance().getReclaimFile()).loadGroups();
        this.file.loadReclaimed();
    }

    @Default
    public void onReclaim(Player player) {
        if (this.file.getGroups() == null || this.file.getGroups().isEmpty()) {
            player.sendMessage(StringUtil.color("&4&l[!] &cNo rewards found for reclaim."));
            return;
        }

        if (this.file.getReclaimed().contains(player.getUniqueId().toString())) {
            player.sendMessage(StringUtil.color("&4&l[!] &cYou have already claimed your rewards for this map."));
            return;
        }

        boolean foundGroup = false;

        for (Map.Entry<String, List<String>> group : this.file.getGroups().entrySet()) {
            String permission = group.getKey();
            if (player.hasPermission("reclaim." + permission.toLowerCase())) {
                foundGroup = true;

                for (String command : group.getValue())
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));

                player.sendMessage(StringUtil.colorFormat("&2&l[!] &7You have claimed your items for rank &a%rank%&a.").replace("%rank%", WordUtils.capitalizeFully(permission)));

                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage(StringUtil.colorFormat(this.file.getString("reclaim." + permission + ".broadcast")).replace("%player%", player.getDisplayName()).replace("%rank%", WordUtils.capitalizeFully(permission)));
                Bukkit.broadcastMessage("");

                this.file.getReclaimed().add(player.getUniqueId().toString());
                break;
            }
        }
        if (!foundGroup)
            player.sendMessage(StringUtil.colorFormat("&4&l[!] &cYou have no rewards to reclaim."));
    }

    @Subcommand("reset")
    @CommandPermission("command.reclaim.reset")
    @CommandCompletion("all|@players")
    public void onResetReclaim(CommandSender sender, String arg) {
        if (arg.equalsIgnoreCase("all")) {
            this.file.getReclaimed().clear();
            sender.sendMessage(StringUtil.color("&2&l[!] &aSuccessfully reset everyone's reclaim."));
        } else {
            Player target = Bukkit.getPlayerExact(arg);
            if (target == null || !target.isOnline()) {
                sender.sendMessage(StringUtil.colorFormat("&4&l[!] &cThe player '{0}' was not found.", arg));
                return;
            }

            if (this.file.getReclaimed().remove(target.getUniqueId().toString())) {
                sender.sendMessage(StringUtil.colorFormat("&2&l[!] &aSuccessfully reset {0}'s reclaim.", target.getDisplayName()));
            } else {
                sender.sendMessage(StringUtil.colorFormat("&4&l[!] &cThe player '{0}' has not reclaimed anything yet.", target.getDisplayName()));
            }
        }
    }

    @Subcommand("reload")
    @CommandPermission("command.reclaim.reload")
    public void onReloadReclaim(CommandSender sender) {
        this.file.reload();
        this.file.loadGroups();
        this.file.loadReclaimed();
    }
}


