package org.infusedpvp.expeditions.struct.bonus;

import org.infusedpvp.expeditions.ExpeditionPlugin;

public class ExpeditionBonus {
  private BonusType type;
  
  private double multi;
  
  private long expireTime;
  
  public void setType(BonusType type) {
    this.type = type;
  }
  
  public void setMulti(double multi) {
    this.multi = multi;
  }
  
  public void setExpireTime(long expireTime) {
    this.expireTime = expireTime;
  }
  
  public BonusType getType() {
    return this.type;
  }
  
  public double getMulti() {
    return this.multi;
  }
  
  public long getExpireTime() {
    return this.expireTime;
  }
  
  public ExpeditionBonus(BonusType type, double multi, long expireTime) {
    this.type = type;
    this.multi = multi;
    this.expireTime = expireTime;
    ExpeditionPlugin.getInstance().getExpeditionManager().getCurrentBonuses().add(this);
  }
  
  public boolean isValid() {
    return (System.currentTimeMillis() < this.expireTime);
  }
  
  public void expire() {
    ExpeditionPlugin.getInstance().getExpeditionManager().getCurrentBonuses().remove(this);
    this.type = null;
    this.multi = 0.0D;
    this.expireTime = 0L;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */