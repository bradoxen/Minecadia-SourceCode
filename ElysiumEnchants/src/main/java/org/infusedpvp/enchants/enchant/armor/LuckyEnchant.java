package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 10, description = "Gain an increased chance of defensive enchantments from activating for a limited time.")
public class LuckyEnchant extends InfusedEnchant {
  public LuckyEnchant() {
    super("Lucky", MaterialList.HELMET_LEGGINGS);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if(!(user instanceof Player) || !(target instanceof Player)) return;
    if (user.hasMetadata("silence")) return;
    if (user.hasMetadata("luckyExtraProcs")) return;

    double chance = 0.125D * enchantLevel;
    if (!RandomUtil.getChance(chance)) return;

    int duration = (enchantLevel <= 3) ? 5 : ((enchantLevel <= 6) ? 8 : ((enchantLevel == 7 || enchantLevel == 8) ? 10 : 12));
    user.setMetadata("luckyExtraProcs", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
    user.sendMessage(Enchants.prefix("&7Lucky is now active. You will be recieving extra defensive procs for " + duration + "s."));
    RunnableBuilder.bind(() -> user.removeMetadata("luckyExtraProcs", Enchants.getInstance())).runSyncLater(duration * 20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */