package org.infusedpvp.enchants.enchant;

import com.rit.sucy.CustomEnchantment;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo
public abstract class InfusedEnchant extends CustomEnchantment {
  private EnchantInfo info;
  private MaterialList materialList;
  private String internalName;
  
  public InfusedEnchant(String name, MaterialList materialList) {
    super(name, materialList.getMaterialArray());
    this.materialList = materialList;
    this.internalName = "";
    this.info = getClass().getAnnotation(EnchantInfo.class);
  }
  
  private void createCoolDown() {}
  
  public InfusedEnchant getRequirement() {
    return null;
  }
  
  public void sendMessage(LivingEntity entity, String message, Object... arguments) {
    String finalMessage = Enchants.prefix("&c&l* " + this.enchantName + " &7" + message, arguments);
    for (Entity other : entity.getNearbyEntities(32.0D, 32.0D, 32.0D)) {
      if (!(other instanceof Player))
        continue; 
      Player player = (Player)other;
      player.sendMessage(finalMessage);
    } 
    entity.sendMessage(finalMessage);
  }
  
  public void sendMessage(LivingEntity entity, Sound sound, float pitch, String message, Object... arguments) {
    String finalMessage = Enchants.prefix("&c&l* " + this.enchantName + " &7" + message, arguments);
    for (Entity other : entity.getNearbyEntities(32.0D, 32.0D, 32.0D)) {
      if (!(other instanceof Player))
        continue; 
      Player player = (Player)other;
      player.sendMessage(finalMessage);
      player.playSound(entity.getLocation(), sound, 1.0F, pitch);
    } 
    entity.sendMessage(finalMessage);
    if (entity instanceof Player) {
      Player p = (Player)entity;
      p.playSound(entity.getLocation(), sound, 1.0F, pitch);
    } 
  }
  
  public EnchantInfo getInfo() {
    return this.info;
  }
  
  public MaterialList getMaterialList() {
    return this.materialList;
  }
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public void setInfo(EnchantInfo info) {
    this.info = info;
  }
  
  public void setInternalName(String internalName) {
    this.internalName = internalName;
  }
  
  public void setMaterialList(MaterialList materialList) {
    this.materialList = materialList;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */