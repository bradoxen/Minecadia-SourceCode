package org.infusedpvp.enchants.enchant.armor.boots;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.Map;
import org.bukkit.EntityEffect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(description = "Increased proc rate over normal Dodge. All fall damage is disabled. Requires Dodge V enchant on item to apply. Once applied, this enchantment can only be extracted from items with Heroic black scrolls.")
public class EtherealDodgeEnchant extends InfusedEnchant implements Listener {
  public EtherealDodgeEnchant() {
    super("Ethereal Dodge", MaterialList.BOOTS);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Dodge") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.DODGE.getEnchant(), -1) >= 5);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player)) return;

    double chance = 0.85D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return;

    event.setDamage(0.0D);
    event.setCancelled(true);

    user.sendMessage(Enchants.prefix("You've dodged your opponent!"));
    user.playEffect(EntityEffect.FIREWORK_EXPLODE);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onFallDamage(EntityDamageEvent event) {
    if (!(event.getEntity() instanceof Player))
      return;

    if (event.getCause() != EntityDamageEvent.DamageCause.FALL)
      return;

    Player player = (Player)event.getEntity();
    ItemStack boots = player.getInventory().getBoots();

    Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(boots);
    int soulLevel = enchants.getOrDefault(this, -1);

    if (soulLevel != -1) {
      event.setCancelled(true);
    }
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.DODGE.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */