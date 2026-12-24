package org.infusedpvp.modules.utils;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.massivecraft.factions.iface.RelationParticipator;
import com.massivecraft.factions.struct.Relation;
import java.util.Collection;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public class FactionUtils {
  public static FPlayer getFPlayer(Player player) {
    return FPlayers.getInstance().getByOfflinePlayer(player);
  }
  
  public static Faction getFaction(Player player) {
    return getFPlayer(player).getFaction();
  }
  
  public static Faction getFaction(FPlayer player) {
    return player.getFaction();
  }
  
  public static boolean isNormal(Faction faction) {
    return (faction != null && faction.isNormal());
  }
  
  public static boolean isWilderness(Faction faction) {
    return (faction != null && faction.isWilderness());
  }
  
  public static boolean isSafeZone(Faction faction) {
    return (faction != null && faction.isSafeZone());
  }
  
  public static boolean isWarZone(Faction faction) {
    return (faction != null && faction.isWarZone());
  }
  
  public static Player getPlayer(FPlayer player) {
    return player.getPlayer();
  }
  
  public static double getPower(Faction faction) {
    return faction.getPower();
  }
  
  public static double getPlayerPower(FPlayer player) {
    return player.getPower();
  }
  
  public static double getPowerMax(Faction faction) {
    return faction.getPowerMax();
  }
  
  public static double getPlayerPowerMin(FPlayer player) {
    return player.getPowerMin();
  }
  
  public static double getPlayerPowerMax(FPlayer player) {
    return player.getPowerMax();
  }
  
  public static String getFactionTag(Faction faction) {
    return faction.getTag();
  }
  
  public static String getFactionID(Faction faction) {
    return faction.getId();
  }
  
  public static String getFactionID(Location location) {
    return getFactionAt(location).getId();
  }
  
  public static boolean isSystemFaction(Location location) {
    return getFactionAt(location).isSystemFaction();
  }
  
  public static String getPlayerFactionID(Player player) {
    return getFPlayer(player).getFactionId();
  }
  
  public static String getPlayerID(FPlayer player) {
    return player.getId();
  }
  
  public static Faction getFactionByID(String id) {
    return Factions.getInstance().getBestTagMatch(id);
  }
  
  public static String getPlayerName(Player player) {
    return getFPlayer(player).getName();
  }
  
  public static Relation getRelationTo(RelationParticipator first, RelationParticipator second) {
    return first.getRelationTo(second);
  }
  
  public static Collection<FPlayer> getFPlayers() {
    return FPlayers.getInstance().getOnlinePlayers();
  }
  
  public static Faction getFactionByTag(String string) {
    return Factions.getInstance().getByTag(string);
  }
  
  public static Faction getFactionAt(Location location) {
    return Board.getInstance().getFactionAt(new FLocation(location));
  }
  
  public static Faction getFactionAt(FLocation location) {
    return Board.getInstance().getFactionAt(location);
  }
  
  public static boolean isFactionMember(Faction faction, FPlayer player) {
    return (faction.getRelationTo(player) == Relation.MEMBER);
  }
  
  public static boolean inSameFaction(Player player, Player other) {
    Relation relation = getFPlayer(player).getRelationTo(getFPlayer(other));
    return (relation == Relation.MEMBER);
  }
  
  public static boolean isInAllyFaction(Player player, Player other) {
    Relation relation = getFPlayer(player).getRelationTo(getFPlayer(other));
    return (relation == Relation.ALLY);
  }
  
  public static boolean isNeutralToFPlayer(FPlayer player, FPlayer other) {
    Relation relation = player.getRelationTo(other);
    return (relation == Relation.NEUTRAL);
  }
  
  public static boolean isEnemyToFPlayer(FPlayer player, FPlayer other) {
    Relation relation = player.getRelationTo(other);
    return (relation == Relation.ENEMY);
  }
  
  public static boolean isTrucedToFPlayer(FPlayer player, FPlayer other) {
    Relation relation = player.getRelationTo(other);
    return (relation == Relation.TRUCE);
  }
  
  public static boolean isAtleastTruce(Faction faction, Faction other) {
    Relation relation = faction.getRelationTo(other);
    return (relation == Relation.ALLY || relation == Relation.MEMBER || relation == Relation.TRUCE || 
      faction.equals(other));
  }
  
  public static boolean isAtleastTruce(FPlayer player, FPlayer other) {
    Relation relation = player.getRelationTo(other);
    return (relation == Relation.ALLY || relation == Relation.MEMBER || relation == Relation.TRUCE || 
      player.equals(other));
  }
  
  public static boolean isAtleastTruce(Player player, Player other) {
    Relation relation = getFPlayer(player).getRelationTo(getFPlayer(other));
    return (relation == Relation.ALLY || relation == Relation.MEMBER || relation == Relation.TRUCE || 
      player.equals(other));
  }
  
  public static ChatColor getRelationColor(Player player, Player other) {
    Faction playerFaction = FPlayers.getInstance().getByPlayer(player).getFaction();
    Faction otherFaction = FPlayers.getInstance().getByPlayer(other).getFaction();
    return playerFaction.getColorTo(otherFaction);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */