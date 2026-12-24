package org.infusedpvp.factionextras.feature.roster.struct;

import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class RosterFaction {
  private LinkedHashMap<UUID, RosterPlayer> rosterPlayers;
  
  public RosterFaction(LinkedHashMap<UUID, RosterPlayer> rosterPlayers) {
    this.rosterPlayers = rosterPlayers;
  }
  
  public List<String> getRosterEncoded() {
    List<String> toReturn = new ArrayList<>();
    for (UUID uuid : new ArrayList<>(rosterPlayers.keySet()))
      toReturn.add(uuid.toString() + ":" + this.rosterPlayers.get(uuid).getRank().name());
    return toReturn;
  }
  
  public void addRosterPlayer(RosterPlayer rosterPlayer) {
    this.rosterPlayers.put(rosterPlayer.getPlayerUUID(), rosterPlayer);
  }
  public void removePlayer(UUID uuid) {
    this.rosterPlayers.remove(uuid);
  }
}
