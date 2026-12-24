package org.infusedpvp.enchants.enchant.weapons;

import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Prevents mobs spawned from a mob spawner to take knockback.")
public class ShackleEnchant extends InfusedEnchant {
  public ShackleEnchant() {
    super("Shackle", MaterialList.MELEE_WEAPONS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (target instanceof org.bukkit.entity.Player)
      return; 
    if (!(target instanceof org.bukkit.entity.Monster))
      return; 
    double chance = getChance(enchantLevel);
    if (!RandomUtil.getChance(chance))
      return; 
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          if (!target.isDead() && target.isValid()) {
            target.setVelocity(new Vector(0, 0, 0));
            target.setNoDamageTicks(0);
            target.setMaximumNoDamageTicks(0);
          } 
        }).runSync();
  }
  
  private double getChance(int level) {
    switch (level) {
      case 1:
        return 50.0D;
      case 2:
        return 75.0D;
    } 
    return 100.0D;
  }
  
  private CreatureSpawnEvent.SpawnReason getSpawnReason(LivingEntity entity) {
    if (entity == null || !entity.hasMetadata("spawn_reason"))
      return CreatureSpawnEvent.SpawnReason.DEFAULT; 
    List<MetadataValue> metadataValueList = entity.getMetadata("spawn_reason");
    for (MetadataValue metadataValue : metadataValueList) {
      Object value = metadataValue.value();
      if (!(value instanceof CreatureSpawnEvent.SpawnReason))
        continue; 
      return (CreatureSpawnEvent.SpawnReason)value;
    } 
    return CreatureSpawnEvent.SpawnReason.DEFAULT;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */