package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Chance to proc two damage events.")
public class DualWieldEnchant extends InfusedEnchant {
  public DualWieldEnchant() {
    super("Dual Wield", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(user instanceof Player) || !(target instanceof Player))
      return; 
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 2.0D : 1.5D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    Player player = (Player)user;
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    double damage = event.getDamage() + RandomUtil.getRandDouble(4.5D, 6.0D) * enchantLevel;
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> target.damage(Math.min(5.0D, damage))).runSyncLater((RandomUtil.getRandInt(4, 7) - enchantLevel));
    EnchantDebug.logDamageTaken((Player)target, damage, "Duel Wield");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */