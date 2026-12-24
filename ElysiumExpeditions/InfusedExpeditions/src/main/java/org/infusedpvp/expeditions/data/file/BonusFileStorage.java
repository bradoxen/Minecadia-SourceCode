package org.infusedpvp.expeditions.data.file;

import java.util.Iterator;
import java.util.UUID;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.bonus.BonusType;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;

public class BonusFileStorage extends Configuration {
  public BonusFileStorage() {
    super("bonuses", ExpeditionPlugin.getInstance());
  }
  
  public void writeBonusToFile(ExpeditionBonus bonus) {
    if (this.config.getConfigurationSection("bonuses") == null)
      this.config.createSection("bonuses"); 
    UUID uuid = UUID.randomUUID();
    this.config.set("bonuses." + uuid + ".type", bonus.getType().name());
    this.config.set("bonuses." + uuid + ".timeExpires", bonus.getExpireTime());
    this.config.set("bonuses." + uuid + ".multi", bonus.getMulti());
    save();
  }
  
  public ExpeditionBonus getFromConfig() {
    if (this.config.getConfigurationSection("bonuses") == null)
      return null; 
    Iterator<String> iterator = this.config.getConfigurationSection("bonuses").getKeys(false).iterator();
    if (iterator.hasNext()) {
      String s = iterator.next();
      UUID id = UUID.fromString(s);
      BonusType type = BonusType.valueOf(this.config.getString("bonuses." + id + ".type"));
      long timeExpirey = this.config.getLong("bonuses." + id + ".timeExpires");
      double multi = this.config.getDouble("bonuses." + id + ".multi");
      return new ExpeditionBonus(type, multi, timeExpirey);
    } 
    return null;
  }
  
  public void clear() {
    this.config.set("bonuses", null);
    save();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */