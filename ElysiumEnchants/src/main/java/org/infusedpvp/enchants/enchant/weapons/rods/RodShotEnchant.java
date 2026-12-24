package org.infusedpvp.enchants.enchant.weapons.rods;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Inflict damage on fishing rod strike.")
public class RodShotEnchant extends InfusedEnchant implements Listener {
  public RodShotEnchant() {
    super("Rod Shot", MaterialList.ROD);
  }
  
  @EventHandler
  public void onPlayerFish(PlayerFishEvent event) {
    if (event.getState() == PlayerFishEvent.State.CAUGHT_ENTITY) {
      Player player = event.getPlayer();
      ItemStack rod = player.getInventory().getItemInHand();
      int level = EnchantmentAPI.getLevelOnEnchant(rod, "Rod Shot");
      if (level > 0) {
        Entity hookedEntity = event.getCaught();
        if (hookedEntity instanceof LivingEntity) {
          LivingEntity target = (LivingEntity)hookedEntity;
          double damage = level * 0.8D;
          target.damage(damage, player);
        } 
      } 
    } 
  }
  
  @EventHandler
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Arrow) {
      Arrow arrow = (Arrow)event.getDamager();
      if (arrow.getShooter() instanceof Player) {
        Player player = (Player)arrow.getShooter();
        ItemStack bow = player.getInventory().getItemInHand();
        int level = EnchantmentAPI.getLevelOnEnchant(bow, "Rod Shot");
        if (level > 0 && 
          event.getEntity() instanceof LivingEntity) {
          LivingEntity target = (LivingEntity)event.getEntity();
          target.damage(level * 0.8D, player);
        } 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */