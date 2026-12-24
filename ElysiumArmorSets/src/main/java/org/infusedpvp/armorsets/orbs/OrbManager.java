package org.infusedpvp.armorsets.orbs;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.ArmorSetRegistry;

public class OrbManager {
  private final ArmorSetRegistry armorSetRegistry;
  
  public OrbManager(ArmorSetRegistry armorSetRegistry) {
    this.armorSetRegistry = armorSetRegistry;
  }
  
  public boolean isOrb(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return item.getBoolean("armorOrb");
  }
  
  public ArmorSet getArmorSetFromOrb(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return null; 
    NBTItem item = new NBTItem(itemStack);
    return this.armorSetRegistry.getByName(item.getString("armorOrb"));
  }
  
  public void activate(Player player, ArmorSet armorSet, EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    armorSet.onAttack(player, (LivingEntity)event.getEntity(), event);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */