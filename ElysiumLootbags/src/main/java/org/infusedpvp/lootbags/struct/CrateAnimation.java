package org.infusedpvp.lootbags.struct;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.animation.RevolvingCircleTask;

public class CrateAnimation {
  private final Player player;
  
  private final LootBag lootBag;
  
  private final Location center;
  
  private final Hologram hologram;
  
  private final TextLine line;
  
  private final int amountToGive;
  
  private RevolvingCircleTask task;
  
  public CrateAnimation(Player player, LootBag lootBag, int amountToGive) {
    this.player = player;
    this.lootBag = lootBag;
    this.amountToGive = amountToGive;

    this.center = player.getEyeLocation().clone();
    this.hologram = HologramsAPI.createHologram(LootBagPlugin.getInstance(), this.center);
    this.hologram.teleport(this.center.clone().add(0.0D, 1.0D, 0.0D));

    this.hologram.appendTextLine(StringUtil.color(lootBag.getDisplayName()));
    this.hologram.appendTextLine("");
    this.hologram.appendTextLine(StringUtil.color("&dUnlock at &dstore.elysiumnetwork.com"));
    this.hologram.appendTextLine("");

    this.line = this.hologram.appendTextLine(StringUtil.color("&6Jackpot Reward"));
    startAnimation();
  }
  
  public void updateHologram(String displayName) {
    this.line.setText(StringUtil.color(displayName));
  }
  
  public void killAnimation() {
    this.task.getSpinningHolograms().clear();
    this.task.getHolograms().forEach(Hologram::delete);
    this.hologram.delete();
    this.task.cancel();
    Logger.log(StringUtil.format("Killing Hologram at X:{0} Y:{1} Z:{2}", this.center.getX(), this.center.getY(), this.center.getZ()));
  }
  
  public void startAnimation() {
    this.task = new RevolvingCircleTask(this);
    this.task.runTaskTimer(LootBagPlugin.getInstance(), 0L, 1L);
  }
  
  public Player getPlayer() {
    return this.player;
  }
  
  public LootBag getLootBag() {
    return this.lootBag;
  }
  
  public Location getCenter() {
    return this.center;
  }
  
  public Hologram getHologram() {
    return this.hologram;
  }
  
  public TextLine getLine() {
    return this.line;
  }
  
  public RevolvingCircleTask getTask() {
    return this.task;
  }
  
  public int getAmountToGive() {
    return this.amountToGive;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */