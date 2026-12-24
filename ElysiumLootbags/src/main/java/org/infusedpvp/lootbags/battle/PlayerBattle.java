package org.infusedpvp.lootbags.battle;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.infusedpvp.lootmanager.struct.Reward;

public class PlayerBattle {
  private Player player;
  
  private boolean isBot;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public void setPlayer(Player player) {
    this.player = player;
  }
  
  private List<Reward> itemsUnboxed = new ArrayList<>();
  
  public List<Reward> getItemsUnboxed() {
    return this.itemsUnboxed;
  }
  
  public void setItemsUnboxed(List<Reward> itemsUnboxed) {
    this.itemsUnboxed = itemsUnboxed;
  }
  
  private double currentValue = 0.0D;
  
  public void setCurrentValue(double currentValue) {
    this.currentValue = currentValue;
  }
  
  public double getCurrentValue() {
    return this.currentValue;
  }
  
  public PlayerBattle(Player player, boolean isBot) {
    this.player = player;
    this.isBot = isBot;
  }
  
  public boolean isBot() {
    return this.isBot;
  }
  
  public void setBot(boolean isBot) {
    this.isBot = isBot;
  }
  
  public void addValue(double val) {
    this.currentValue += val;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */