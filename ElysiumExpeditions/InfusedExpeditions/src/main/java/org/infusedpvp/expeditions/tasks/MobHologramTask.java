package org.infusedpvp.expeditions.tasks;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.utils.ProgressBarUtils;

public class MobHologramTask extends BukkitRunnable {
  private final LivingEntity entity;
  
  private final ExpeditionMob mob;
  
  private final TextLine name;
  
  private final TextLine health;
  
  private final Hologram hologram;
  
  public MobHologramTask(ExpeditionMob mob, LivingEntity entity) {
    this.mob = mob;
    this.entity = entity;
    this.hologram = HologramsAPI.createHologram(ExpeditionPlugin.getInstance(), entity.getLocation().add(0.0D, entity.getEyeHeight() + 1.0D, 0.0D));

    this.name = this.hologram.appendTextLine(StringUtil.color(mob.getDisplayName()));
    this.health = this.hologram.appendTextLine(ProgressBarUtils.getProgressBar((int)entity.getHealth(), (int)entity.getMaxHealth(), 20, '■', ChatColor.GREEN, ChatColor.RED));

    ExpeditionPlugin.getInstance().getExpeditionManager().getTasks().add(this);
  }
  
  private void updateHealth() {
    if (this.hologram == null || this.hologram.isDeleted())
      return;

    this.health.setText(ProgressBarUtils.getProgressBar((int)this.entity.getHealth(), (int)this.entity.getMaxHealth(), 20, '■', ChatColor.GREEN, ChatColor.RED));
    this.hologram.teleport(this.entity.getLocation().add(0.0D, this.entity.getEyeHeight() + 1.0D, 0.0D));
  }
  
  public void run() {
    if (this.entity.isDead()) {
      ExpeditionPlugin.getInstance().getExpeditionManager().getTasks().remove(this);
      this.hologram.delete();
      cancel();
    } 
    updateHealth();
  }
  
  public Hologram getHologram() {
    return this.hologram;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */