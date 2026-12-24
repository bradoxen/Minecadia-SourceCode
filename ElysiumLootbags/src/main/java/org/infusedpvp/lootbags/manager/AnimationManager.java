package org.infusedpvp.lootbags.manager;

import java.util.HashMap;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.infusedpvp.lootbags.struct.CrateAnimation;

public class AnimationManager {
  private final HashMap<UUID, CrateAnimation> animationHashMap = new HashMap<>();
  
  public void addPlayer(Player player, CrateAnimation crateAnimation) {
    this.animationHashMap.put(player.getUniqueId(), crateAnimation);
  }
  
  public HashMap<UUID, CrateAnimation> getAnimationHashMap() {
    return this.animationHashMap;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */