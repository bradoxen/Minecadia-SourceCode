package org.infusedpvp.enchants.enchant.armor;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 7, description = "Chance to gain temporary invisibility and invincibility.")
public class SpectralEnchant extends InfusedEnchant implements Listener {
  public static Map<UUID, Cooldown> cooldowns;
  
  public static Map<UUID, Cooldown> spectralNotify;
  
  public SpectralEnchant() {
    super("Spectral", MaterialList.ARMOR);
    cooldowns = new HashMap<>();
    spectralNotify = new HashMap<>();
  }
  
  public void resetCoolDown(Player player) {
    Cooldown cooldown = cooldowns.get(player.getUniqueId());
    if (cooldown == null || cooldown.isOver())
      return; 
    cooldown.stop();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    Cooldown cooldown = cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = 0.15D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (target != null && 
      target instanceof Player) {
      ItemStack targetHeld = ((Player)target).getItemInHand();
      if (targetHeld != null && targetHeld.getType() != Material.AIR && EnchantmentAPI.itemHasEnchantment(targetHeld, "Ghostbuster")) {
        int level = EnchantmentAPI.getLevelOnEnchant(targetHeld, "Ghostbuster");
        if (RandomUtil.getChance((level * 6))) {
          target.setMetadata("spectralBypass", new FixedMetadataValue(Enchants.getInstance(), true));
          target.sendMessage(Enchants.prefix("You can now hit through your opponents &3Spectral&7!"));
        } else {
          target.sendMessage(Enchants.prefix("You were unlucky, you were not able to pierce your opponents &3Spectral&7!"));
        } 
      } 
    } 
    user.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 1), true);
    user.setMetadata("spectral", new FixedMetadataValue(Enchants.getInstance(), true));
    ParticleEffect.SPELL_INSTANT.display(user.getLocation(), 0.0F, 0.0F, 0.0F, 1.0F, 10);
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          if (user.hasMetadata("spectral"))
            user.removeMetadata("spectral", Enchants.getInstance());
          if (target != null && target.hasMetadata("spectralBypass"))
            target.removeMetadata("spectralBypass", Enchants.getInstance());
        }).runSyncLater(58L);
    cooldowns.put(user.getUniqueId(), new Cooldown(120L));
    if (LunarClientAPI.getInstance().isRunningLunarClient((Player)user))
      LunarClientAPI.getInstance().sendPacket((Player)user, new LCPacketCooldown("&3Spectral", 120000L, 373)); 
  }
  
  @EventHandler
  public void onRespawn(PlayerRespawnEvent event) {
    resetCoolDown(event.getPlayer());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player))
      return; 
    Player victim = (Player)event.getEntity();
    if (!victim.hasMetadata("spectral"))
      return; 
    Player attacker = (Player)event.getDamager();
    if (!attacker.hasMetadata("spectralBypass") && !attacker.hasMetadata("soulReaper")) {
      event.setCancelled(true);
      Cooldown cooldown = spectralNotify.get(attacker.getUniqueId());
      if (cooldown != null && !cooldown.isOver())
        return; 
      attacker.sendMessage(Enchants.prefix(victim.getName() + " is currently in Spectral Mode!"));
      spectralNotify.put(attacker.getUniqueId(), new Cooldown(10L));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */