package org.infusedpvp.features.types.capturepoint.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.google.common.collect.Lists;
import com.massivecraft.factions.FPlayers;

import java.util.ArrayList;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.capturepoint.cachers.CapturePointCacher;
import org.infusedpvp.features.types.capturepoint.enums.CapType;

@CommandAlias("capture|capturepoint")
public class CapturePointCommand extends BaseCommand {
    @Default
    public void onDefault(Player player) {
        CapturePointCacher capper = CapturePointCacher.getLongestPlayerAlive(CapType.SPAWN);
        player.sendMessage("");
        player.sendMessage(StringUtil.color("&2&lCapture Point"));
        FPlayers fPlayers = FPlayers.getInstance();
        String spawnMessage = (capper == null) ? "N/A" : (

                fPlayers.getByPlayer(capper.getPlayer()).getRole().getPrefix() +
                        ChatColor.stripColor(fPlayers.getByPlayer(capper.getPlayer()).getFaction().getTag()) + " " +
                        capper.getPlayerName() + " " +
                        StringUtil.color("&7[") + capper.formatTimeCapped(capper.getLMSTime()) + "]");
        player.sendMessage(StringUtil.color("&2&l • &fCurrent Capturer: &a" + spawnMessage));
        if (capper != null) {
            player.sendMessage(StringUtil.color("&2&l • &fTotal Earned: &a") +
                    StringUtil.formatMoney(capper.getMoneyEarned()) +
                    StringUtil.color("&2 + &b") +
                    StringUtil.formatMoneySymbol(capper.getExperienceEarned()) + " XP");
            player.sendMessage(StringUtil.color("&2&l • &fLast Location: &2") +
                    (int) capper.getPlayer().getLocation().getX() +
                    StringUtil.color(" x &2") +
                    (int) capper.getPlayer().getLocation().getY() +
                    StringUtil.color(" y &2") +
                    (int) capper.getPlayer().getLocation().getZ() +
                    StringUtil.color(" z"));
        }
        player.sendMessage(StringUtil.color("&2&l • &fNearby Players: &a") +
                CapturePointCacher.getPlayersAround(CapType.SPAWN));
        player.sendMessage("");
        player.sendMessage(StringUtil.color("&7Use &f/capture top &7to view all Capture players in order of duration."));
        player.sendMessage("");
    }

    @Subcommand("top")
    public void onTop(Player player, @Default("1") int page) {
        FPlayers fPlayers = FPlayers.getInstance();
        int totalPages = 1 + CapturePointCacher.getCachers().size() / 10;
        player.sendMessage(StringUtil.color("&a&lTop Surviving Players (&2&l" + page + "&a&l/&2&l" + totalPages + "&a&l)"));
        ArrayList<CapturePointCacher> cachers = Lists.newArrayList();
        int i = (page - 1) * 10;
        while (i < (page - 1) * 10 + 10 && i < CapturePointCacher.getCachers().size()) {
            CapturePointCacher cacher = CapturePointCacher.getCachers().get(i);
            long capping = cacher.getMilisecondsPlayerWasCapping();
            int pos = 0;
            for (CapturePointCacher x : cachers) {
                if (x.getMilisecondsPlayerWasCapping() < capping)
                    break;
                pos++;
            }
            cachers.add(pos, cacher);
            i++;
        }
        i = 0;
        while (i < cachers.size()) {
            CapturePointCacher capper = cachers.get(i);
            if (capper == null) {
                cachers.remove(i);
                i = 0;
            } else {
                String playerMessage = StringUtil.color("&a&l") + (i + 1) + ". " +
                        StringUtil.color("&2&l") +
                        fPlayers.getByPlayer(capper.getPlayer()).getRole().getPrefix() +
                        ChatColor.stripColor(fPlayers.getByPlayer(capper.getPlayer()).getFaction().getTag()) + " " +
                        capper.getPlayerName() +
                        StringUtil.color("&2") + ": " +
                        capper.formatTimeCapped(capper.getSecondsPlayerWasCapping());
                if (i == 0)
                    playerMessage = playerMessage + StringUtil.color("&2&l • &fCapture Point for &a&l[&2") + capper.formatTimeCapped(capper.getLMSTime()) + StringUtil.color("&a&l]");
                player.sendMessage(playerMessage);
            }
            i++;
        }
    }
}


 