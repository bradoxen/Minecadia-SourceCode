package org.infusedpvp.factionextras.feature.roster.listener;

import com.massivecraft.factions.*;
import com.massivecraft.factions.event.FPlayerJoinEvent;
import com.massivecraft.factions.event.FPlayerLeaveEvent;
import com.massivecraft.factions.event.FactionCreateEvent;
import com.massivecraft.factions.event.FactionDisbandEvent;
import com.massivecraft.factions.struct.Role;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.infusedpvp.factionextras.feature.roster.FRosterFeature;
import org.infusedpvp.factionextras.feature.roster.struct.RosterFaction;
import org.infusedpvp.factionextras.feature.roster.FRosterFeature;
import org.infusedpvp.factionextras.feature.roster.struct.RosterFaction;

import java.util.UUID;


public class RosterListener implements Listener {

    private FRosterFeature feature;

    public RosterListener(FRosterFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onPlayerJoin(FPlayerJoinEvent event) {
        Role role = event.getfPlayer().getRole();
        if(role == Role.RECRUIT) {
            return;
        }
        if(event.getReason() == FPlayerJoinEvent.PlayerJoinReason.CREATE) {
            feature.getManager().tryToRegister(event.getFaction());
            feature.getManager().addPlayerToRoster(event.getFaction(), event.getfPlayer().getPlayer());
            return;
        }
        if(!feature.getManager().getLoadedFactions().containsKey(event.getFaction().getTag())) {
            feature.getManager().tryToRegister(event.getFaction());
            return;
        }
        FPlayer player = event.getfPlayer();
        if(player.getPlayer() != null && player.isAdminBypassing())
            return;
        event.setCancelled(true);
        if(player.getPlayer() != null && !feature.getManager().isOnRoster(event.getFaction(), player.getPlayer()))
            player.getPlayer().sendMessage(feature.prefix("&cYou must be on {0}'s roster to join.", event.getFaction().getTag()));
    }

    @EventHandler
    public void onPlayerLeave(FPlayerLeaveEvent event) {
        Player player = event.getfPlayer().getPlayer();
        if (player == null || !player.isOnline())
            return;
        if (event.getReason() == FPlayerLeaveEvent.PlayerLeaveReason.DISBAND)
            return;
        if (!feature.getManager().getLoadedFactions().containsKey(event.getFaction().getTag())) {
            feature.getManager().tryToRegister(event.getFaction());
        }
    }

    @EventHandler
    public void onCreate(FactionCreateEvent event) {
        feature.getManager().tryToRegister(event.getFPlayer().getFaction());
    }

    @EventHandler
    public void onDisband(FactionDisbandEvent event) {
        feature.getRosters().config.set(event.getFaction().getTag(), null);
        feature.getRosters().save();
        feature.getManager().getLoadedFactions().remove(event.getFaction().getTag());
    }

    @EventHandler
    public void onShortcut(PlayerCommandPreprocessEvent event) {
        if(event.getMessage().contains("/f roster")) {
            event.setMessage("/roster");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        String msg = e.getMessage().toLowerCase();
        String[] split = msg.split(" ");
        if (split.length < 3)
            return;
        if (!msg.startsWith("/f join "))
            return;
        Faction faction = Factions.getInstance().getByTag(split[2]);
        if (faction == null) {
            return;
        }
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(e.getPlayer());
        if (faction.isSystemFaction() && !fPlayer.isAdminBypassing()) {
            e.getPlayer().sendMessage(feature.prefix("&cYou don't have the permission to join system factions."));
            e.setCancelled(true);
            return;
        }
        if (fPlayer.hasFaction() && !fPlayer.isAdminBypassing()) {
            e.getPlayer().sendMessage(feature.prefix("&cYou are already in a faction and cannot join."));
            e.setCancelled(true);
            return;
        }
        RosterFaction rosterFaction = feature.getManager().getLoadedFactions().get(faction.getTag());
        if (!rosterFaction.getRosterPlayers().containsKey(e.getPlayer().getUniqueId())) {
            return;
        }
        int nowSize = faction.getSize();
        int maxSize = Conf.factionMemberLimit;
        if (nowSize >= maxSize && maxSize > 0) {
            feature.getManager().performFactionRosterJoin(faction, e.getPlayer(), true);
        } else if (feature.getManager().performFactionRosterJoin(faction, e.getPlayer(), false)) {

        }
        e.setCancelled(true);
    }
}
