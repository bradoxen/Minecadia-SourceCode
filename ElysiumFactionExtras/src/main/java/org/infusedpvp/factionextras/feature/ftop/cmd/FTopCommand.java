package org.infusedpvp.factionextras.feature.ftop.cmd;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.struct.FTopMenu;
import org.infusedpvp.factionextras.feature.ftop.struct.IFactionsTopCallback;
import org.infusedpvp.factionextras.feature.ftop.struct.ValuedLocation;
import org.infusedpvp.factionextras.feature.ftop.util.FTopUtil;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@CommandAlias("ftop|factiontop|fwealth")
public class FTopCommand extends BaseCommand {

    private final FTopFeature feature;

    public FTopCommand(FTopFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        new FTopMenu().getInventory().open(player);
    }

    @Subcommand("recalculate")
    @CommandPermission("enforced.admin")
    public void onRecalculate(CommandSender sender) {
        if (feature.getManager().isSyncing()) {
            sender.sendMessage(feature.prefix("&cAlready syncing value."));
            return;
        }
        sender.sendMessage(feature.prefix("&7Resyncing data."));
        feature.getManager().commandSync(new IFactionsTopCallback() {
            public void response() {
                sender.sendMessage(feature.prefix("&aFactions top successfully resynchronized."));
                feature.getManager().setTopFactionsMap(FTopUtil.organizeFactionMap(feature.getManager().getTopFactionsMap()));
                feature.getManager().topFacs();
            }

            public void update(String update) {
                if (this.cooldown > 0) {
                    this.cooldown--;
                    return;
                }
                this.cooldown = 200;
                sender.sendMessage(StringUtil.color(update));
            }
        });

    }


    public List<String> getFactions() {
        List<String> factions = new ArrayList<>();
        for(Map.Entry<String, Map<Location, ValuedLocation>> entry : FTopUtil.organizeFactionMap(feature.getManager().getTopFactionsMap()).entrySet()) {
            factions.add(entry.getKey());
        }
        return factions;
    }

}