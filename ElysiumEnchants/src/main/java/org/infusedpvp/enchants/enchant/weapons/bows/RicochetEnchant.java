package org.infusedpvp.enchants.enchant.weapons.bows;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Your arrows will rebound off of surfaces you hit.")
public class RicochetEnchant extends InfusedEnchant implements Listener {
  public RicochetEnchant() {
    super("Ricochet", MaterialList.BOW);
  }
  
  @EventHandler
  public void onProjectileHit(ProjectileHitEvent event) {
    if (!(event.getEntity() instanceof Arrow))
      return; 
    Arrow arrow = (Arrow)event.getEntity();
    if (!(arrow.getShooter() instanceof Player))
      return; 
    Player player = (Player)arrow.getShooter();
    ItemStack itemStack = player.getItemInHand();
    int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(EnchantType.RICOCHET.getEnchant(), -1);
    if (level <= 0)
      return; 
    Vector currentVelocity = arrow.getVelocity();
    Block hitBlock = arrow.getWorld().getBlockAt(arrow.getLocation());
    BlockFace hitFace = hitBlock.getFace(arrow.getLocation().getBlock());
    Vector newVelocity = currentVelocity.clone();
    if (hitFace != null)
      switch (hitFace) {
        case NORTH:
        case SOUTH:
          newVelocity.setZ(-currentVelocity.getZ());
          break;
        case EAST:
        case WEST:
          newVelocity.setX(-currentVelocity.getX());
          break;
        case UP:
        case DOWN:
          newVelocity.setY(-currentVelocity.getY());
          break;
      }  
    arrow.setVelocity(newVelocity.multiply(0.8D));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */