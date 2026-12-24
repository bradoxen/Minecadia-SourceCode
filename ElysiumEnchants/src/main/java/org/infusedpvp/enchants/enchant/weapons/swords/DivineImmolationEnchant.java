package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

@EnchantInfo(maxLevel = 4, expeditionEnchant = true, description = "Active soul enchant. Your weapons are imbued with divine fire, turning all your physical attacks into Area of Effect spells and igniting divine fire upon all nearby enemies.")
public class DivineImmolationEnchant extends InfusedEnchant implements Listener {
  private final Set<Player> diviners;
  
  private final Map<UUID, Cooldown> cooldown;
  
  public DivineImmolationEnchant() {
    super("Divine Immolation", MaterialList.SWORD_RODS);
    this.diviners = new HashSet<>();
    this.cooldown = new HashMap<>();
    RunnableBuilder.bind(() -> {
          Iterator<Player> iterator = this.diviners.iterator();
          while (iterator.hasNext()) {
            Player player = iterator.next();
            if (!player.isOnline() || player.isDead()) {
              iterator.remove();
              continue;
            } 
            Cooldown cooldown = this.cooldown.get(player.getUniqueId());
            if (cooldown != null && !cooldown.isOver())
              return; 
            if (SoulGem.isSoulMode(player)) {
              NotificationFeature feature = FeatureManager.getInstance().getByClass(NotificationFeature.class);
              if (!feature.isDisabledFor(player, NotificationType.ENCHANT_SOUNDS))
                player.playSound(player.getLocation(), Sound.EAT, 0.3F, 0.0F); 
            } 
          } 
        }).runAsyncTimer(100L, 10L);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (!(user instanceof Player))
      return; 
    Cooldown cooldown = this.cooldown.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (!SoulGem.isSoulMode((Player)user))
      return; 
    if (!SoulGem.updateSoulGem((Player)user, 25, false, "Divine Immolation"))
      return; 
    if (!user.hasMetadata("no_divine_cooldown"))
      this.cooldown.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(4, 7))); 
    double range = (enchantLevel == 1) ? 5.0D : ((enchantLevel == 2) ? 7.0D : ((enchantLevel == 3) ? 8.0D : 10.0D));
    for (Entity entity : user.getNearbyEntities(range, range, range)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (!((Player)user).canSee(other))
        continue; 
      if (FactionUtil.isAlly((Player)user, other))
        continue; 
      if (!LocUtil.canPvp(other, other.getLocation()))
        continue; 
      if (other.hasMetadata("immuneDivineImmolation") || other.hasMetadata("wraithInvis"))
        continue; 

      other.setFireTicks(30 * enchantLevel);
      other.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck!", this.enchantName));
      other.setMetadata("divineImmolation", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
      RunnableBuilder.bind(() -> other.removeMetadata("divineImmolation", Enchants.getInstance())).runSyncLater(30L * enchantLevel);
    } 
    ParticleEffect.SPELL_INSTANT.display(user.getLocation(), 0.0F, 1.0F, 0.0F, 2.0F, 20);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!player.hasMetadata("divineImmolation"))
      return; 
    int enchantLevel = player.getMetadata("divineImmolation").get(0).asInt();
    event.setDamage(event.getDamage() + enchantLevel);
    EnchantDebug.logDamageTaken(player, event.getDamage(), "Divine Immolation");
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onDrop(PlayerDropItemEvent event) {
    this.diviners.remove(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onDeath(PlayerDeathEvent event) {
    this.diviners.remove(event.getEntity());
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.diviners.remove(event.getPlayer());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onItemHeld(PlayerItemHeldEvent event) {
    Player player = event.getPlayer();
    if (!this.diviners.remove(player)) {
      ItemStack itemStack = player.getInventory().getItem(event.getNewSlot());
      if (itemStack == null)
        return; 
      if (!EnchantmentAPI.itemHasEnchantment(itemStack, name()))
        return; 
      this.diviners.add(player);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */