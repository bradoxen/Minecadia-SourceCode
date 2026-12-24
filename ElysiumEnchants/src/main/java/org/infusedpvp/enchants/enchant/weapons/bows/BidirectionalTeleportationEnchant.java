package org.infusedpvp.enchants.enchant.weapons.bows;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "A chance to repel an enemy towards you, or trap them for 1-2 seconds. Requires Teleportation V on item to apply.")
public class BidirectionalTeleportationEnchant extends InfusedEnchant implements Listener {
  public Map<UUID, Cooldown> cooldowns;
  
  public BidirectionalTeleportationEnchant() {
    super("Bidirectional Teleportation", MaterialList.BOW);
    setInternalName("bidirectionalTeleportationEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Teleportation") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.TELEPORTATION.getEnchant(), -1) >= 5);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.TELEPORTATION.getEnchant();
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Arrow) || !(event.getEntity() instanceof Player))
      return; 
    Arrow arrow = (Arrow)event.getDamager();
    if (!(arrow.getShooter() instanceof Player))
      return; 
    Player player = (Player)arrow.getShooter();
    Player other = (Player)event.getEntity();
    ItemStack itemStack = player.getItemInHand();
    int level = EnchantmentAPI.getEnchantments(itemStack).getOrDefault(this, -1);
    if (level <= 0)
      return; 
    Cooldown cooldown = this.cooldowns.get(player.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (FactionUtil.isAlly(player, other)) {
      Location location = other.getLocation().clone();
      location.setPitch(player.getLocation().getPitch());
      location.setYaw(player.getLocation().getYaw());
      player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
      player.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
    } else {
      if (other.hasMetadata("glitchMask"))
        return; 
      if (this.cooldowns.get(player.getUniqueId()) != null && !this.cooldowns.get(player.getUniqueId()).isOver())
        return; 
      Location location2 = other.getLocation();
      if (!LocUtil.canPvp(other, location2))
        return; 
      double chance = 7.5D * level;
      if (!RandomUtil.getChance(chance))
        return; 
      player.playEffect(EntityEffect.FIREWORK_EXPLODE);
      if (RandomUtil.getChance(90.0D)) {
        EntityUtil.pullEntity(player, other, RandomUtil.getRandDouble(1.5D, 2.5D));
      } else if (!other.hasMetadata("freezeImmunity")) {
        other.setWalkSpeed(0.0F);
        RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> other.setWalkSpeed(0.2F)).runSyncLater(20L * RandomUtil.getRandInt(1, 3));
      } 
      this.cooldowns.put(player.getUniqueId(), new Cooldown(15L));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */