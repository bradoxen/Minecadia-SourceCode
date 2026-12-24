package org.infusedpvp.enchants.enchant.weapons.bows;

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
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Active soul enchant. Your bow is enchanted with enderpearl blocking magic, damaged players will be unable to use enderpearls for up to 20 seconds, and will lose up to 10 enderpearls from their inventory.")
public class TeleblockEnchant extends InfusedEnchant implements Listener {
  public Map<UUID, Cooldown> cooldowns;
  
  public TeleblockEnchant() {
    super("Teleblock", MaterialList.BOW);
    setInternalName("teleblockEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {

    if(!(target instanceof Player) || !(user instanceof Player)) return;

    if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE)
      return; 
    if (!(event.getDamager() instanceof org.bukkit.entity.Arrow))
      return; 
    if (!SoulGem.isSoulMode((Player)user))
      return; 
    if (target.hasMetadata("teleblock"))
      return; 
    if (!SoulGem.updateSoulGem((Player)user, RandomUtil.getRandInt(10, 20), false, "Teleblock"))
      return; 
    Player player = (Player)user;
    Player other = (Player)target;
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    int lostEnderpearls = RandomUtil.getRandInt(1, 10);
    this.cooldowns.put(other.getUniqueId(), new Cooldown(20L));
    other.getInventory().remove(new ItemStack(Material.ENDER_PEARL, lostEnderpearls));
    other.sendMessage(Enchants.prefix("You've been teleblocked by &c{0}&7. Your enderpearls have been blocked for &c20&7 seconds and have lost &c-{1}&7 enderpearls from your inventory.", player.getName(), lostEnderpearls));
    player.sendMessage(Enchants.prefix("You've teleblocked &c{0}&7. His enderpearls have been blocked for &a20&7 seconds and has lost &a-{1}&7 enderpearls from their inventory.", other.getName(), lostEnderpearls));
    ParticleEffect.SPELL_INSTANT.display(user.getLocation(), 0.0F, 1.0F, 0.0F, 2.0F, 20);
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() != Material.ENDER_PEARL)
      return; 
    if (!this.cooldowns.containsKey(player.getUniqueId()) || this.cooldowns.get(player.getUniqueId()).isOver())
      return; 
    event.setCancelled(true);
    player.sendMessage(Enchants.prefix("Your enderpearls are still blocked for &c{0}&7.", this.cooldowns.get(player.getUniqueId()).getFormattedTime()));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */