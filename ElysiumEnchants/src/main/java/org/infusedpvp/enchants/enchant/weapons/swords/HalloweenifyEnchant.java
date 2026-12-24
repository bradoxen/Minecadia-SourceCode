package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.Arrays;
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
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Replaces your opponent's helmet with a pumpkin for a short period of time.")
public class HalloweenifyEnchant extends InfusedEnchant implements Listener {
  private static final Map<UUID, ItemStack> helmets = new HashMap<>();
  
  private final Map<UUID, Cooldown> cooldowns;
  
  private final PotionEffectType[] negativeEffects;
  
  public HalloweenifyEnchant() {
    super("Halloweenify", MaterialList.BOWS_RODS);
    this.cooldowns = new HashMap<>();
    this.negativeEffects = new PotionEffectType[] { PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS };
  }
  
  public static void invalidateHelmet(UUID uuid) {
    helmets.remove(uuid);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = 0.05D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (target.hasMetadata("carverMask")) {
      target.sendMessage(Enchants.prefix("You have blocked &c{0}'s &6Halloweenify&7 with your &6&lCarver Mask&7!", user.getName()));
      user.sendMessage(Enchants.prefix("&c{0}'s&7 has blocked your &6Halloweenify&7 with their &6&lCarver Mask&7!", target.getName()));
      return;
    } 
    Player targetPlayer = (Player)target;
    ItemStack helmet = targetPlayer.getInventory().getHelmet();
    if (helmet == null || !MaterialList.HELMET.hasMaterial(helmet.getType()))
      return; 
    helmets.put(target.getUniqueId(), helmet.clone());
    targetPlayer.getInventory().setHelmet(new ItemBuilder(Material.PUMPKIN).name("&c" + user.getName() + "'s Pumpkin"));
    targetPlayer.updateInventory();
    RunnableBuilder.bind(() -> {
          ItemStack itemStack = helmets.remove(targetPlayer.getUniqueId());
          if (itemStack != null) {
            targetPlayer.getInventory().setHelmet(itemStack);
            RunnableBuilder.bind(() -> {
                  Arrays.stream(this.negativeEffects).forEach(targetPlayer::removePotionEffect);
                  targetPlayer.sendMessage(Enchants.prefix("You have been blessed!"));
                }).runSyncLater(20L);
          } 
          targetPlayer.updateInventory();
        }).runSyncLater(15L * enchantLevel);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(240L));
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onDeath(PlayerDeathEvent event) {
    event.getDrops().removeIf(this::isPumpkin);
    ItemStack itemStack = helmets.remove(event.getEntity().getUniqueId());
    if (itemStack != null)
      event.getDrops().add(itemStack); 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onQuit(PlayerQuitEvent event) {
    this.cooldowns.remove(event.getPlayer().getUniqueId());
    ItemStack itemStack = helmets.remove(event.getPlayer().getUniqueId());
    if (itemStack != null)
      event.getPlayer().getInventory().addItem(itemStack);
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onKick(PlayerKickEvent event) {
    this.cooldowns.remove(event.getPlayer().getUniqueId());
    ItemStack itemStack = helmets.remove(event.getPlayer().getUniqueId());
    if (itemStack != null)
      event.getPlayer().getInventory().addItem(itemStack);
  }
  
  private boolean isPumpkin(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() != Material.PUMPKIN)
      return false; 
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasDisplayName())
      return false; 
    String displayName = itemMeta.getDisplayName();
    return displayName.endsWith("'s Pumpkin");
  }
  
  @EventHandler
  public void onPlayerDamage(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (helmets.containsKey(player.getUniqueId())) {
      double damage = event.getDamage();
      double reducedDamage = damage * 0.9D;
      event.setDamage(reducedDamage);
      EnchantDebug.logDamageReduced(player, reducedDamage, "Halloweenify (1 Tap Patch)");
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */