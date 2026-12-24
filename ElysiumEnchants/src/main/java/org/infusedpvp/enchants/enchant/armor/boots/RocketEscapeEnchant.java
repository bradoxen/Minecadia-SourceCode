package org.infusedpvp.enchants.enchant.armor.boots;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.EntityEffect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Chance to blast off into the air at low health.")
public class RocketEscapeEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public RocketEscapeEnchant() {
    super("Rocket Escape", MaterialList.BOOTS);
    setInternalName("rocketEscapeEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (user.getHealth() > 10.0D)
      return;

    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());

    if (cooldown != null && !cooldown.isOver())
      return;

    double chance = 12.0D * enchantLevel;

    if (!RandomUtil.getChance(chance))
      return;

    if (attacker instanceof Player) {
      Player other = (Player) attacker;

      ItemStack itemStack = other.getItemInHand();

      if (itemStack != null && MaterialList.SWORD.hasMaterial(itemStack.getType()) && EnchantmentAPI.itemHasEnchantment(itemStack, "Sabotage") && SoulGem.isSoulMode(other) && SoulGem.updateSoulGem(other, 100, false)) {
        other.sendMessage(Enchants.prefix("You've cancelled &c{0}&7's Rocket Escape!", user.getName()));
        user.sendMessage(Enchants.prefix("Your Rocket Escape was cancelled &c{0}&7!", other.getName()));

        this.cooldowns.put(user.getUniqueId(), new Cooldown(10L));
        return;
      }
    }

    double yVelocity = (enchantLevel == 1) ? 1.3D : ((enchantLevel == 2) ? 1.4D : ((enchantLevel == 3) ? 1.5D : 1.3D));

    user.setVelocity(user.getVelocity().multiply(1.3D).setY(yVelocity));
    user.playEffect(EntityEffect.FIREWORK_EXPLODE);

    this.cooldowns.put(user.getUniqueId(), new Cooldown(90L));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */