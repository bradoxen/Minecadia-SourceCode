package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.bukkit.selections.Selection;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.infusedpvp.features.FeaturesPlugin;

@CommandAlias("wclaim|warzoneclaim|warzone")
public class WarzoneClaimCommand extends BaseCommand {

    private final WorldEditPlugin worldEditPlugin;

    public WarzoneClaimCommand(WorldEditPlugin worldEditPlugin) {
        this.worldEditPlugin = worldEditPlugin;
    }

    @Default
    public void onClaim(Player player) {
        if (player == null) return;

        // Get the WorldEdit selection
        Selection selection = worldEditPlugin.getSelection(player);
        if (selection == null || selection.getMaximumPoint() == null || selection.getMinimumPoint() == null) {
            player.sendMessage(FeaturesPlugin.prefix(ChatColor.RED + "You must finish setting up your WorldEdit selection."));
            return;
        }

        int maxX = selection.getMaximumPoint().getChunk().getX();
        int maxZ = selection.getMaximumPoint().getChunk().getZ();
        int minX = selection.getMinimumPoint().getChunk().getX();
        int minZ = selection.getMinimumPoint().getChunk().getZ();

        player.sendMessage(FeaturesPlugin.prefix(ChatColor.DARK_RED + "[Running Warzone Claim]"));

        int claimCount = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (player.getWorld() == null) continue;

                FLocation fLocation = new FLocation(player.getWorld().getName(), x, z);
                Faction facAt = Board.getInstance().getFactionAt(fLocation);

                if (facAt == null) continue;

                if (facAt.isWarZone()) {
                    continue;
                }

                Board.getInstance().setFactionAt(Factions.getInstance().getWarZone(), fLocation);
                claimCount++;
            }
        }

        player.sendMessage(FeaturesPlugin.prefix(ChatColor.GREEN + "Completed warzone claiming task. Total claims: " + claimCount));
    }
}
