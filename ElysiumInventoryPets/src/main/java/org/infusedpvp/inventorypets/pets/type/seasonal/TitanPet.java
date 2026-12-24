package org.infusedpvp.inventorypets.pets.type.seasonal;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.v1_8_R3.EntityLiving;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class TitanPet extends InventoryPet implements Listener {
  private final PotionEffectType[] negativeEffects;
  
  public TitanPet() {
    super("Titan", "Titan", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzJlNWE5ODRjMzZlZTczMjE3Y2I0YjAzMmQyMTM2MDk2YWZiMWQ3NjEwNDU1OWExNTM5OWI5YzBjNGQyN2NmNiJ9fX0=");
    setDescription("Clear all debuffs, automatic /fix all, deal more base and critical hit damage for a short period of time.");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
    this.negativeEffects = new PotionEffectType[] { PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS };
  }
  
  public String getCooldownString() {
    return "3 minutes";
  }
  
  public int getCooldown(int level) {
    return (level >= 100) ? 120 : 180;
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 50 &7- &f1.05x base damage&7, &f1.1x critical hit damage", "&f51 ➟ 99 &7- &f1.1x base damage&7, &f1.15x critical hit damage", "&f100 &7- &fCooldown reduced to 2 minutes");
  }
  
  public void applyActiveEffect(Player player, int level) {
    Arrays.asList(this.negativeEffects).forEach(player::removePotionEffect);
    repairArmor(player);
    double[] damageMultipliers = getValues(level);
    player.setMetadata("titan_pet", new FixedMetadataValue(PetsPlugin.getInstance(), damageMultipliers));
    RunnableBuilder.bind(() -> player.removeMetadata("titan_pet", PetsPlugin.getInstance())).runSyncLater(120L);
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onEntityDamage(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Player) {
      Entity damager = event.getDamager();
      if (!damager.hasMetadata("titan_pet"))
        return; 
      Player player = (Player)damager;
      EntityLiving entityLiving = ((CraftLivingEntity)damager).getHandle();
      double[] damageMultipliers = (double[])damager.getMetadata("titan_pet").get(0).value();
      boolean crit = (player.getFallDistance() > 0.0F && !player.isOnGround() && !entityLiving.k_() && !entityLiving.V() && !player.hasPotionEffect(PotionEffectType.BLINDNESS) && player.getVehicle() == null && event.getDamage() > 0.0D);
      if (crit) {
        event.setDamage(event.getDamage() * damageMultipliers[1]);
        return;
      } 
      event.setDamage(event.getDamage() * damageMultipliers[0]);
    } 
  }
  
  private double[] getValues(int level) {
    if (level > 50)
      return new double[] { 1.1D, 1.15D }; 
    return new double[] { 1.05D, 1.1D };
  }
  
  private void repairArmor(Player player) {
    for (ItemStack stack : player.getInventory().getArmorContents()) {
      if (stack != null && stack.getType() != Material.AIR)
        stack.setDurability((short)0); 
    } 
    player.updateInventory();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */