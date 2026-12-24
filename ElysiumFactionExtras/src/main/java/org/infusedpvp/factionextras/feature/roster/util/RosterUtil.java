package org.infusedpvp.factionextras.feature.roster.util;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.struct.Role;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RosterUtil {

    public static List<OfflinePlayer> getOfflinePlayers(Faction faction) {
        List<OfflinePlayer> players = new ArrayList<>();
        if(faction == null || faction.isSystemFaction()) {
            return players;
        }
        faction.getFPlayers().forEach(fPlayer -> {
            if(fPlayer == null || fPlayer.isOffline()) {
                players.add(Bukkit.getOfflinePlayer(UUID.fromString(fPlayer.getId())));
            }
        });
        return players;
    }

}
