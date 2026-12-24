package org.infusedpvp.features.types.staff;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import com.massivecraft.factions.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.features.types.staff.manager.Report;

import java.util.*;

public class StaffCommand extends BaseCommand {
    private final StaffFeature feature;

    public StaffCommand(StaffFeature feature) {
        this.feature = feature;
    }

    @HelpCommand("help")
    @CommandPermission("infused.staff")
    public void onHelp(Player player) {
        player.sendMessage(this.feature.prefix("&cUsage: /staffmode - Toggle Staff Mode."));
        player.sendMessage(this.feature.prefix("&cUsage: /staffchat - Communicate to other online staff."));
        player.sendMessage(this.feature.prefix("&cUsage: /freeze - Freeze a player."));
        player.sendMessage(this.feature.prefix("&cUsage: /reports - View current player reports."));
    }

    @CommandAlias("staffmode|staff")
    @CommandPermission("infused.staffmode")
    public void onStaffMode(Player player) {
        if (this.feature.getStaffManager().isInStaffMode(player)) {
            player.sendMessage(this.feature.prefix("&cYou have disabled staff mode. &7(Automatically Unvanished)"));
            this.feature.getStaffManager().removeStaffMode(player);
            return;
        }

        player.sendMessage(this.feature.prefix("&aYou have enabled staff mode. &7(Automatically Vanished)"));
        this.feature.getStaffManager().setActiveStaff(player);
    }

    @CommandAlias("vanish|v|ev|evanish")
    @CommandPermission("infused.vanish")
    public void onVanish(Player player) {
        Set<UUID> vanishedStaff = this.feature.getStaffManager().getVanishedStaff();

        if(vanishedStaff.contains(player.getUniqueId())) {
            vanishedStaff.remove(player.getUniqueId());
            player.sendMessage(this.feature.prefix("&cYou have disabled vanish mode."));

            Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
            players.removeIf(lPlayer -> lPlayer.hasPermission("infused.vanish"));
            players.forEach(lPlayer -> lPlayer.showPlayer(player));
        } else if(!vanishedStaff.contains(player.getUniqueId())) {
            vanishedStaff.add(player.getUniqueId());
            player.sendMessage(this.feature.prefix("&aYou have enabled vanish mode."));

            Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
            players.removeIf(lPlayer -> lPlayer.hasPermission("infused.vanish"));
            players.forEach(lPlayer -> lPlayer.hidePlayer(player));
        }
    }

    @CommandAlias("staffchat|sc")
    @CommandPermission("infused.staffchat")
    public void onStaffChat(Player player, @Optional String string) {
        if(string != null) {
            Bukkit.getOnlinePlayers().forEach(lPlayer -> {
                if(lPlayer.hasPermission("infused.staffchat")) {
                    lPlayer.sendMessage(CC.translate("&9[Staff] " + player.getDisplayName() + "&7: &f" + string));
                }
            });
            return;
        }

        Set<UUID> staffChat = this.feature.getStaffManager().getStaffChat();

        if(staffChat.contains(player.getUniqueId())) {
            staffChat.remove(player.getUniqueId());
            player.sendMessage(this.feature.prefix("&cYou have disabled staff chat."));
        } else if(!staffChat.contains(player.getUniqueId())) {
            staffChat.add(player.getUniqueId());
            player.sendMessage(this.feature.prefix("&aYou have enabled staff chat."));
        }
    }

    @CommandAlias("freeze")
    @CommandPermission("infused.freeze")
    @CommandCompletion("@players")
    public void onFreeze(Player player, OnlinePlayer target) {
        if (target == null || !target.getPlayer().isOnline()) {
            player.sendMessage(this.feature.prefix("&cYou cannot freeze a player that is offline."));
            return;
        }

        if (this.feature.getStaffManager().isFrozen(target.getPlayer())) {
            this.feature.getStaffManager().unfreezePlayer(target.getPlayer());
            player.sendMessage(this.feature.prefix("You have unfroze " + target.getPlayer().getName() + "."));
            return;
        }

        this.feature.getStaffManager().freezePlayer(target.getPlayer());
        player.sendMessage(this.feature.prefix("You have frozen " + target.getPlayer().getName() + "."));
    }

    @CommandAlias("reports")
    @CommandPermission("infused.staffmode")
    public void onReports(Player player) {
        PaginatedMenu menu = new PaginatedMenu("All Current Reports", 6, 28);
        menu.fillSides(Button.PLACEHOLDER);
        menu.setButton(4, new ItemBuilder(Material.BOOK).name("&a&lHelp").lore("", "&f • Right Click to remove.", ""));

        for (Report report : this.feature.getStaffManager().getReports()) {
            menu.addButton(new Button(new ItemBuilder(Material.EMERALD).name("&c&lReport").lore("", "&c • Reporter: " + report.getSender().getName(), "&c • Target: " + report.getReported().getName(), "&c • Reason: " + report.getReason(), "", "&7&oTime Sent: " + report.getTimeFormatted(), ""), (player1, clickInformation) -> {
                if (clickInformation.getClickType().isRightClick()) {
                    report.expire();
                    player1.getOpenInventory().close();
                }
            }));
        }

        menu.buildInventory();
        menu.show(player);
    }
}


