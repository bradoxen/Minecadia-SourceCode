package org.infusedpvp.factionextras.feature.roster.struct;

import com.massivecraft.factions.struct.Role;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class RosterPlayer implements Comparable<RosterPlayer>, ConfigurationSerializable {
  private Role rank;
  
  private String faction;
  
  private UUID playerUUID;
  
  public RosterPlayer(String faction, UUID uuid, Role rank) {
    this.faction = faction;
    this.rank = rank;
    this.playerUUID = uuid;
  }
  
  public Map<String, Object> serialize() {
    Map<String, Object> serialized = new HashMap<>();
    serialized.put("rank", this.rank);
    serialized.put("faction", this.faction);
    serialized.put("playerUUID", this.playerUUID);
    return serialized;
  }

  @Override
  public int compareTo(@NotNull RosterPlayer o) {
    if (o.getRank().value > getRank().value)
      return -1;
    if (o.getRank().value <= getRank().value)
      return 1;
    return -1;
  }
}