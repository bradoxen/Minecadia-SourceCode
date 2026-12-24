for package org.infusedpvp.expeditions.struct.chest;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;

public class ChestLocation {
  private final Location location;
  
  private final ExpeditionTier tier;
  
  private final List<ExpeditionMob> mobs;
  
  private ChestStatus status;
  
  private int lastTick;
  
  private Hologram hologram;
  
  private TextLine firstLine;
  
  private TextLine secondLine;
  
  private List<LivingEntity> activeMobs;
  
  private UUID assignedUUID;
  
  private int timeToRemove;
  
  public ChestLocation(Location location, ExpeditionTier tier, UUID assignedUUID) {
    this.location = location;
    this.tier = tier;
    this.assignedUUID = assignedUUID;
    this.mobs = ExpeditionPlugin.getInstance().getExpeditionMobManager().filterMobsForTier(tier);
    this.status = ChestStatus.WAITING;
    this.lastTick = 30;
    this.hologram = HologramsAPI.createHologram(ExpeditionPlugin.getInstance(), location.clone().add(0.5D, 2.0D, 0.5D));
    this.firstLine = this.hologram.appendTextLine(StringUtil.color(this.status.getDisplayName()));
    this.hologram.appendTextLine("");
    this.secondLine = this.hologram.appendTextLine(StringUtil.color(StringUtil.color(this.status.getLore().replace("{0}", TimeUtil.formatSeconds(this.lastTick)))));
    this.activeMobs = new ArrayList<>();
    ExpeditionPlugin.getInstance().getExpeditionManager().getLocations().add(this);
    location.getBlock().setMetadata("ExpChest", new FixedMetadataValue(ExpeditionPlugin.getInstance(), assignedUUID));
  }
  
  public void spawnEntities() {
    int toSpawn = 3;
    if (this.tier.getRequirementLevel() == 100)
      toSpawn = RandomUtil.getRandInt(3, 4); 
    for (int i = 0; i < toSpawn; i++) {
      ExpeditionMob mob = this.mobs.get(RandomUtil.getRandInt(0, this.mobs.size() - 1));
      LivingEntity living = mob.spawn(this.location.clone().add(RandomUtil.getRandDouble(-1.0D, 1.0D), 1.0D, RandomUtil.getRandDouble(-1.0D, 1.0D)));
      living.setMetadata("expoMob", new FixedMetadataValue(ExpeditionPlugin.getInstance(), mob.getName()));
      living.setMetadata("expoUuid", new FixedMetadataValue(ExpeditionPlugin.getInstance(), this.assignedUUID.toString()));
      this.activeMobs.add(living);
    } 
    this.timeToRemove = 180;
  }
  
  public void updateHologram(boolean title) {
    if (title)
      this.firstLine.setText(StringUtil.color(this.status.getDisplayName())); 
    this.secondLine.setText(StringUtil.color(this.status.getLore().replace("{0}", TimeUtil.formatSeconds(this.lastTick))));
  }
  
  public boolean isPlayerNearby() {
    return !PlayerUtils.getNearbyPlayers(this.location, 10.0D, 10.0D, 10.0D).isEmpty();
  }
  
  public void updateTick() {
    if (this.lastTick <= 0) {
      if (isPlayerNearby()) {
        setStatus(ChestStatus.ATTACKING);
        spawnEntities();
        updateHologram(true);
        return;
      } 
      setLastTick(30);
    } 
    updateHologram(false);
    this.lastTick--;
  }
  
  public Location getLocation() {
    return this.location;
  }
  
  public ExpeditionTier getTier() {
    return this.tier;
  }
  
  public ChestStatus getStatus() {
    return this.status;
  }
  
  public void setStatus(ChestStatus status) {
    this.status = status;
  }
  
  public int getLastTick() {
    return this.lastTick;
  }
  
  public void setLastTick(int lastTick) {
    this.lastTick = lastTick;
  }
  
  public Hologram getHologram() {
    return this.hologram;
  }
  
  public void setHologram(Hologram hologram) {
    this.hologram = hologram;
  }
  
  public TextLine getFirstLine() {
    return this.firstLine;
  }
  
  public void setFirstLine(TextLine firstLine) {
    this.firstLine = firstLine;
  }
  
  public TextLine getSecondLine() {
    return this.secondLine;
  }
  
  public void setSecondLine(TextLine secondLine) {
    this.secondLine = secondLine;
  }
  
  public List<ExpeditionMob> getMobs() {
    return this.mobs;
  }
  
  public List<LivingEntity> getActiveMobs() {
    return this.activeMobs;
  }
  
  public void setActiveMobs(List<LivingEntity> activeMobs) {
    this.activeMobs = activeMobs;
  }
  
  public UUID getAssignedUUID() {
    return this.assignedUUID;
  }
  
  public void setAssignedUUID(UUID assignedUUID) {
    this.assignedUUID = assignedUUID;
  }
  
  public int getTimeToRemove() {
    return this.timeToRemove;
  }
  
  public void setTimeToRemove(int timeToRemove) {
    this.timeToRemove = timeToRemove;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */