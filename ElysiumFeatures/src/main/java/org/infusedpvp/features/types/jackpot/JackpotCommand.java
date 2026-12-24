package org.infusedpvp.features.types.jackpot;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;
import org.infusedpvp.features.types.jackpot.data.Jackpot;

@CommandAlias("jackpot|jp|lottery")
public class JackpotCommand extends BaseCommand {
    private final JackpotFeature jackpotFeature;

    @ConstructorProperties({"jackpotSystem"})
    public JackpotCommand(JackpotFeature jackpotFeature) {
        this.jackpotFeature = jackpotFeature;
    }

    @Default
    @Subcommand("info")
    public void onJackpot(Player player) {
        Jackpot jackpot = this.jackpotFeature.getJackpot();
        if (jackpot != null) {
            jackpot.sendInformation(player);
        } else {
            player.sendMessage(this.jackpotFeature.prefix("&cThere is no active jackpot right now."));
        }
    }

    @Subcommand("buy")
    public void onBuy(Player player) {
        Jackpot jackpot = this.jackpotFeature.getJackpot();
        if (jackpot == null) {
            player.sendMessage(this.jackpotFeature.prefix("&cThere is no active jackpot right now."));
            return;
        }
        this.jackpotFeature.getBuyMenu().show(player);
    }

    @Subcommand("draw|stop")
    @CommandPermission("command.jackpot")
    public void onDraw(Player player) {
        Jackpot jackpot = this.jackpotFeature.getJackpot();
        if (jackpot == null) {
            player.sendMessage(this.jackpotFeature.prefix("&cThere is no active jackpot right now."));
            return;
        }
        jackpot.chooseWinner();
    }

    @Subcommand("start")
    @CommandPermission("command.jackpot")
    public void onStart(Player player) {
        Jackpot jackpot = this.jackpotFeature.getJackpot();
        if (jackpot != null) {
            player.sendMessage(this.jackpotFeature.prefix("&cThere is already an active jackpot right now."));
            return;
        }
        this.jackpotFeature.setJackpot(new Jackpot());
        this.jackpotFeature.setNextJackpot(0L);
        this.jackpotFeature.getJackpot().start();
    }
}


