package org.infusedpvp.envoys.event;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.infusedpvp.commons.event.InfusedEvent;

public class EnvoyOpenEvent extends InfusedEvent implements Cancellable {
   private final String envoyType;
   private final Player player;
   private final Block block;
   private boolean cancelled;

   public EnvoyOpenEvent(String envoyType, Player player, Block block) {
      this.envoyType = envoyType;
      this.player = player;
      this.block = block;
   }

   public String getEnvoyType() {
      return this.envoyType;
   }

   public Player getPlayer() {
      return this.player;
   }

   public Block getBlock() {
      return this.block;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }
}
