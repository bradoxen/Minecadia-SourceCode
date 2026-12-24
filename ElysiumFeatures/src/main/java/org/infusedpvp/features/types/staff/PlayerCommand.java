package org.infusedpvp.features.types.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staff.manager.Report;

public class PlayerCommand extends BaseCommand {
    private final Map<UUID, Cooldown> cooldowns;

    private final StaffFeature staffFeature;

    public PlayerCommand(StaffFeature staffFeature) {
        this.staffFeature = staffFeature;
        this.cooldowns = new HashMap<>();
    }

    @CommandAlias("report")
    @CommandCompletion("@players")
    public void onReport(Player player, OnlinePlayer target, String reason) {
        if (target == null || !target.getPlayer().isOnline()) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou must report a player that is online."));
            return;
        }
        if (reason.equalsIgnoreCase(" ")) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou must provide a reason to report a player."));
            return;
        }
        Cooldown cooldown = this.cooldowns.get(player.getUniqueId());
        if (cooldown != null && !cooldown.isOver() && !player.isOp()) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou are on a cooldown for sending reports."));
            player.sendMessage(StringUtil.color("&7Cooldown Time: " + cooldown.getFormattedTime()));
            return;
        }
        player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou have submitted a report against " + target.getPlayer().getName() + "."));
        new Report(player, target.getPlayer(), reason);
        this.cooldowns.put(player.getUniqueId(), new Cooldown(300L));
    }
}


