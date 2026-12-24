package org.infusedpvp.factionextras.feature.roster.manager;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.massivecraft.factions.struct.Role;
import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.factionextras.feature.roster.FRosterFeature;
import org.infusedpvp.factionextras.feature.roster.data.RosterSave;
import org.infusedpvp.factionextras.feature.roster.struct.RosterFaction;
import org.infusedpvp.factionextras.feature.roster.struct.RosterPlayer;
import org.infusedpvp.factionextras.feature.roster.util.RosterUtil;
import java.util.*;
@Getter
public class FRosterManager {

    private FRosterFeature feature;
    private Map<String, RosterFaction> loadedFactions;

    public FRosterManager(FRosterFeature feature) {
        this.feature = feature;
        this.loadedFactions = new HashMap<>();
        setup();
        load();
    }

    @SneakyThrows
    public void setup() {
        for (Faction faction: Factions.getInstance().getAllFactions()) {
            if (faction.isSystemFaction())
                continue;
            tryToRegister(faction);
        }
    }

    @SneakyThrows
    public void load() {
        for(String s : feature.getRosters().config.getKeys(false)) {
            Faction faction = Factions.getInstance().getByTag(s);
            if(faction == null) {
                feature.getRosters().config.set(s, null);
                continue;
            }
            LinkedHashMap<UUID, RosterPlayer> rosterMap = new LinkedHashMap<>();
            for(String encoded : feature.getRosters().getStringList(s + ".players")) {
                String[] split = encoded.split(":");
                UUID uuid = UUID.fromString(split[0]);
                Role role = Role.fromString(split[1]);
                rosterMap.put(uuid, new RosterPlayer(s, uuid, role));
            }
            RosterFaction roster = new RosterFaction(rosterMap);
            this.loadedFactions.put(s, roster);
        }
        Logger.log("Loaded " + loadedFactions.size() + " Faction Rosters!");
    }

    @SneakyThrows
    public void save(Faction faction) {
        tryToRegister(faction);
        RosterFaction rosterFaction = loadedFactions.get(faction.getTag());
        feature.getRosters().config.set(faction.getTag() + ".players", rosterFaction.getRosterEncoded());
        feature.getRosters().save();
    }

    public void addPlayerToRoster(Faction faction, Player player) {
        tryToRegister(faction);
        RosterFaction rosterFaction = loadedFactions.get(faction.getTag());
        RosterPlayer rosterPlayer = new RosterPlayer(faction.getTag(), player.getUniqueId(), Role.NORMAL);
        rosterFaction.addRosterPlayer(rosterPlayer);
        save(faction);
    }

    public void addPlayerToRoster(Faction faction, UUID uuid) {
        tryToRegister(faction);
        RosterFaction rosterFaction = loadedFactions.get(faction.getTag());
        RosterPlayer rosterPlayer = new RosterPlayer(faction.getTag(), uuid, Role.NORMAL);
        rosterFaction.addRosterPlayer(rosterPlayer);
        save(faction);
    }

    public void setRosterPlayerRole(Faction faction, UUID uuid, Role role) {
        tryToRegister(faction);
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        RosterPlayer rosterPlayer = rosterFaction.getRosterPlayers().get(uuid);
        rosterPlayer.setRank(role);
        save(faction);
    }

    public void removePlayerFromRoster(Faction faction, Player player) {
        tryToRegister(faction);
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        rosterFaction.removePlayer(player.getUniqueId());
        save(faction);
    }

    public void removePlayerFromRoster(Faction faction, UUID uuid) {
        tryToRegister(faction);
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        rosterFaction.removePlayer(uuid);
        save(faction);
    }

    public boolean canFactionKick(Faction faction, Player kicker) {
        if (FPlayers.getInstance().getByPlayer(kicker).isAdminBypassing())
            return true;
        tryToRegister(faction);
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        return rosterFaction != null && !RosterUtil.getOfflinePlayers(faction).isEmpty();
    }

    public boolean isOnRoster(Faction faction, Player player) {
        tryToRegister(faction);
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        return rosterFaction.getRosterPlayers().containsKey(player.getUniqueId());
    }

    public boolean hasLeader(Faction faction) {
        for(OfflinePlayer offline : RosterUtil.getOfflinePlayers(faction)) {
            if(FPlayers.getInstance().getByOfflinePlayer(offline).getRole() == Role.LEADER) {
                return true;
            }
        }
        return false;
    }

    public OfflinePlayer getRotated(Faction faction) {
        List<OfflinePlayer> offline = RosterUtil.getOfflinePlayers(faction);
        if(offline.isEmpty()) {
            return null;
        }
        OfflinePlayer toRemove = RosterUtil.getOfflinePlayers(faction).isEmpty() ? null : RosterUtil.getOfflinePlayers(faction).get(RandomUtil.getRandInt(0, RosterUtil.getOfflinePlayers(faction).size() - 1));
        return toRemove;
    }

    public boolean performFactionRosterJoin(Faction faction, Player player, boolean kick) {
        RosterFaction rosterFaction = this.loadedFactions.get(faction.getTag());
        RosterPlayer rosterPlayer = rosterFaction.getRosterPlayers().get(player.getUniqueId());
        Role role = rosterFaction.getRosterPlayers().get(player.getUniqueId()).getRank();
        FPlayer joiner = FPlayers.getInstance().getByPlayer(player);
        if (kick) {
            OfflinePlayer canRemove = getRotated(faction);
            if (canRemove == null) {
                player.sendMessage(feature.prefix("&cThis faction is full, you may not join now."));
                return false;
            }
            FPlayer offline = FPlayers.getInstance().getByOfflinePlayer(canRemove);
            for (Player toSend : faction.getOnlinePlayers()) {
                toSend.sendMessage(feature.prefix("{0} has rotated in the faction, kicking {1}.", player.getName(), offline.getName()));
            }
            Role theirRole = offline.getRole();
            offline.leave(false);
            joiner.setFaction(faction, false);
            if(role == Role.LEADER) {
                if(theirRole == Role.LEADER && hasLeader(faction)) {
                    FPlayers.getInstance().getByPlayer(player).setRole(Role.LEADER);
                } else {
                    FPlayers.getInstance().getByPlayer(player).setRole(Role.COLEADER);
                }
            } else {
                FPlayers.getInstance().getByPlayer(player).setRole(rosterPlayer.getRank());
            }
            player.sendMessage(feature.prefix("You have rotated into {0}.", faction.getTag()));
            return true;
        }
        if(role == Role.LEADER) {
            if(hasLeader(faction)) {
                role = Role.LEADER;
                faction.getFPlayerAdmin().setRole(Role.COLEADER);
            } else {
                role = Role.COLEADER;
            }
        }
        joiner.setFaction(faction, false);
        Role finalRole = role;
        faction.getOnlinePlayers().forEach(player1 -> player1.sendMessage(feature.prefix("{0} has rotated into the faction as a {1}.", player.getName(), finalRole.getRoleCapitalized())));
        FPlayers.getInstance().getByPlayer(player).setRole(finalRole);
        return true;
    }

    public boolean tryToRegister(Faction faction) {
        if(feature.getRosters().getConfig().contains(faction.getTag())) {
            return false;
        }
        RosterSave save = feature.getRosters();
        save.config.createSection(faction.getTag());
        RosterFaction roster = new RosterFaction(new LinkedHashMap<>());
        loadedFactions.put(faction.getTag(), roster);
        for(OfflinePlayer offline : RosterUtil.getOfflinePlayers(faction))
            roster.addRosterPlayer(new RosterPlayer(faction.getTag(), offline.getUniqueId(), FPlayers.getInstance().getByOfflinePlayer(offline).getRole()));
        for(Player online : faction.getOnlinePlayers())
            roster.addRosterPlayer(new RosterPlayer(faction.getTag(), online.getUniqueId(), FPlayers.getInstance().getByPlayer(online).getRole()));
        save.config.set(faction.getTag() + ".players",  roster.getRosterEncoded());
        save.save();
        return true;
    }
}
