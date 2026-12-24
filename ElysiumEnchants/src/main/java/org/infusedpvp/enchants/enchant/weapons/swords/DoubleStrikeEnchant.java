package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "A chance to attack twice in one swing. All your enchantments can re-proc on this second attack, and it occurs instantly.")
public class DoubleStrikeEnchant extends InfusedEnchant {
  public DoubleStrikeEnchant() {
    super("Double Strike", MaterialList.SWORD);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if(!(user instanceof Player) || !(target instanceof Player)) return;

    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 2.0D : 1.5D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    Player player = (Player)user;
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
    for (Map.Entry<CustomEnchantment, Integer> entry : enchants.entrySet()) {
      CustomEnchantment enchant = entry.getKey();
      int level = entry.getValue();
      enchant.applyEffect(user, target, level, event);
    } 
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Double Strike");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */