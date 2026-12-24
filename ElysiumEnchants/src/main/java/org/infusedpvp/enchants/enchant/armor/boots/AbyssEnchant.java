package org.infusedpvp.enchants.enchant.armor.boots;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "When at low health, you have a chance to freeze enemies in a 6 block radius for a short amount of time.")
public class AbyssEnchant extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns;
  
  public AbyssEnchant() {
    super("Abyss", MaterialList.BOOTS);
    setInternalName("abyssEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if(!(user instanceof Player)) return;
    if (user.getHealth() - event.getFinalDamage() > 20.0D) return;
    if (user.hasMetadata("silence")) return;

    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());

    if (cooldown != null && !cooldown.isOver())
      return;

    double chance = 0.05D * enchantLevel;

    if (!RandomUtil.getChance(chance))
      return;

    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(60, 120)));
    Player player = (Player) user;

    LocUtil.getNearbyPlayers(player, 6.0D, true, false).forEach(other -> {

          if (!FactionUtil.isAlly(player, other) && !other.hasMetadata("freezeImmunity")) {
            if(other.hasMetadata("blindfoldStarItem"))
              return;

            other.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck!", this.enchantName));
            other.setWalkSpeed(0.0F);

            RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
                  if (other.isOnline() && !other.isDead())
                    other.setWalkSpeed(0.2F); 
                }).runSyncLater(enchantLevel * 20L * 2L);
          } 
        });
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */