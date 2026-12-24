package org.infusedpvp.enchants.enchant.weapons;

import com.rit.sucy.EnchantmentAPI;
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
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "More consecutive hits cause more damage to be dealt. Chance to not have your Rage stacks broken. Requires Rage VI enchant on item to apply.")
public class KillstreakEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, HitInfo> hits;
  
  public KillstreakEnchant() {
    super("Killstreak", MaterialList.WEAPONS);
    this.hits = new HashMap<>();
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Rage") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.RAGE.getEnchant(), -1) >= 6);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.RAGE.getEnchant();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (event.isCancelled()) return;

    HitInfo hitInfo = this.hits.computeIfAbsent(user.getUniqueId(), id -> new HitInfo());

    if (hitInfo.lastTarget != target || System.currentTimeMillis() - hitInfo.lastHit >= 5000L)
      hitInfo.count.set(0); 
    double multiple = enchantLevel * 0.0375D;
    int stack = Math.min(hitInfo.count.incrementAndGet(), 6);
    double damageMultiple = stack * multiple + 1.0D;
    event.setDamage(event.getDamage() * Math.max(1.0D, Math.min(2.8D, damageMultiple)));
    hitInfo.lastHit = System.currentTimeMillis();
    hitInfo.lastTarget = target;
    if (stack >= 3)
      target.getWorld().playEffect(target.getLocation().clone().add(Math.random(), 0.5D, Math.random()), Effect.STEP_SOUND, 152);

    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Killstreak");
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
    if (!RandomUtil.getChance(enchantLevel * 2.5D))
      return; 
    this.hits.remove(user.getUniqueId());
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