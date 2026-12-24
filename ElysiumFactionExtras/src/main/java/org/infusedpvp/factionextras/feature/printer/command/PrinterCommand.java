package org.infusedpvp.factionextras.feature.printer.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.modules.utils.FactionUtils;

import java.util.List;
import java.util.stream.Collectors;

@CommandAlias("printer")
public class PrinterCommand extends BaseCommand {

    private final PrinterFeature feature;

    public PrinterCommand(PrinterFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(Player player) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (!fPlayer.hasFaction()) {
            player.sendMessage(feature.prefix("&cYou must be in a faction to use this command."));
            return;
        }
        FLocation location = new FLocation(fPlayer.getPlayer().getLocation());
        if (Board.getInstance().getFactionAt(location) != fPlayer.getFaction()) {
            player.sendMessage(feature.prefix("&cYou must be in your own claim to use printer."));
            return;
        }
        List<Player> players =  fPlayer.getPlayer().getNearbyEntities(16, 16, 16).stream().filter(Player.class::isInstance).map(Player.class::cast).collect(Collectors.toList());
        if(!players.stream().filter(p -> player.canSee(p) && !FactionUtils.isAtleastTruce(player, p) && !player.hasMetadata("vanish")).collect(Collectors.toList()).isEmpty()) {
            player.sendMessage(feature.prefix("&cYou cannot enable printer with enemies nearby."));
            return;
        }
        double playerBalance = CommonsPlugin.getInstance().getEconomy().getBalance(player);
        if (playerBalance <= feature.getManager().getExitThreshold()) {
            player.sendMessage(feature.prefix("&cYou don't have enough money to use this command."));
            return;
        }
        if (feature.getManager().isInPrinter(player)) {
            feature.getManager().printerDisable(player);
        } else {
            feature.getManager().printerEnable(player);
        }
    }
}
