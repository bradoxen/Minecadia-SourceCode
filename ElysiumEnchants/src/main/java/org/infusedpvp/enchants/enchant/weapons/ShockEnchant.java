package org.infusedpvp.enchants.enchant.weapons;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, expeditionEnchant = true, description = "Raises down an electric shock on your opponent, stunning and damaging them.")
public class ShockEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public ShockEnchant() {
    super("Shock", MaterialList.MELEE_WEAPONS);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, final LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return;

    if (user.hasMetadata("silence"))
      return;

    if (event.isCancelled())
      return;

    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return;

    double chance = 0.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return;

    if (target.hasMetadata("naturesWrath"))
      return;

    if (!SoulGem.isSoulMode((Player)user))
      return;

    if (!SoulGem.updateSoulGem((Player)user, 200, true, "Shock"))
      return;

    final int shockCounter = Math.min(enchantLevel - 1, 10);
    float playerspeed = 0.0F;

    if (target.hasMetadata("freezeImmunity"))
      playerspeed = 0.2F;

    ((Player)target).setWalkSpeed(playerspeed);
    target.setMetadata("shock", new FixedMetadataValue(Enchants.getInstance(), true));
    sendMessage(user, "{0} &c(&7200 Souls&c)", user.getName());
    new BukkitRunnable() {
        int i = 0;
        
        public void run() {
          if (target.isDead()) {
            ((Player) target).setWalkSpeed(0.2F);
            target.removeMetadata("shock", Enchants.getInstance());
            cancel();
            return;
          }

          if (this.i < shockCounter) {
            if (!LocUtil.canPvp((Player) target, target.getLocation()))
              return;

            target.getWorld().strikeLightningEffect(target.getLocation());
            target.damage(8.0D);
            this.i++;
          } else {
            ((Player)target).setWalkSpeed(0.2F);
            target.removeMetadata("shock", Enchants.getInstance());
            cancel();
          } 
        }
      }.runTaskTimer(Enchants.getInstance(), 0L, 15L);

    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(35, 45)));
    IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 12.0D, StringUtil.color("&C&l* SHOCK [&7" + shockCounter + "s&c&l] *"));
  }
  
  @EventHandler
  public void onJoinEvent(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (player.getWalkSpeed() < 0.2F)
      player.setWalkSpeed(0.2F); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */