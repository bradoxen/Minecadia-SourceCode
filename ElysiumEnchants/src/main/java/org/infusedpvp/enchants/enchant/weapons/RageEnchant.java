package org.infusedpvp.enchants.enchant.weapons;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Effect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.ActionBar;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, expeditionEnchant = true, description = "More consecutive hits cause more damage to be dealt.")
public class RageEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, HitInfo> hits;
  
  public RageEnchant() {
    super("Rage", MaterialList.WEAPONS);
    this.hits = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (event.isCancelled()) return;

    HitInfo hitInfo = this.hits.computeIfAbsent(user.getUniqueId(), id -> new HitInfo());

    if (hitInfo.lastTarget != target || System.currentTimeMillis() - hitInfo.lastHit >= 5000L) {
      hitInfo.count.set(0);
    }

    double damageIncrease = enchantLevel * 0.0375D;

    int stack = Math.min(hitInfo.count.incrementAndGet(), 4);

    double damageMultiple = stack * damageIncrease + 1.0D;

    double newDamage = event.getDamage() * Math.max(1.0D, Math.min(2.8D, damageMultiple));

    hitInfo.lastHit = System.currentTimeMillis();

    hitInfo.lastTarget = target;

    if (user instanceof Player) {
      if (user.hasMetadata("travelerStarItem")) {
        newDamage *= 1.05D;
      }
      ActionBar actionBar = new ActionBar("&6Rage Stack: &f" + stack);
      actionBar.send((Player)user);
    }

    event.setDamage(newDamage);
    if (stack >= 3)
      target.getWorld().playEffect(target.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 152); 
    if (user instanceof Player)
      EnchantDebug.logDamageIncrease((Player)user, newDamage, "Rage"); 
  }
  
  public void applyFishEffect(LivingEntity user, LivingEntity target, int enchantLevel, PlayerFishEvent event) {
    if (target == null)
      return; 
    HitInfo hitInfo = this.hits.computeIfAbsent(user.getUniqueId(), id -> new HitInfo());
    if (hitInfo.lastTarget != target || System.currentTimeMillis() - hitInfo.lastHit >= 5000L)
      hitInfo.count.set(0); 
    hitInfo.lastHit = System.currentTimeMillis();
    hitInfo.lastTarget = target;
    int stack = Math.min(hitInfo.count.incrementAndGet(), 6);
    if (stack >= 3)
      target.getWorld().playEffect(target.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 152); 
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (attacker == null)
      return; 
    this.hits.remove(user.getUniqueId());
    if (user instanceof Player && this.hits.containsKey(user.getUniqueId())) {
      ActionBar actionBar = new ActionBar("&6Rage Stack: &cBROKEN");
      actionBar.send((Player)user);
    } 
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.hits.remove(event.getPlayer().getUniqueId());
  }
  
  @EventHandler
  public void onKick(PlayerKickEvent event) {
    this.hits.remove(event.getPlayer().getUniqueId());
  }
  
  @EventHandler
  public void onDeath(PlayerDeathEvent event) {
    this.hits.remove(event.getEntity().getUniqueId());
  }
  
  private static class HitInfo {
    private long lastHit;
    
    private LivingEntity lastTarget;
    
    private final AtomicInteger count = new AtomicInteger();
    
    public void setLastHit(long lastHit) {
      this.lastHit = lastHit;
    }
    
    public long getLastHit() {
      return this.lastHit;
    }
    
    public AtomicInteger getCount() {
      return this.count;
    }
    
    public LivingEntity getLastTarget() {
      return this.lastTarget;
    }
    
    private HitInfo() {}
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */