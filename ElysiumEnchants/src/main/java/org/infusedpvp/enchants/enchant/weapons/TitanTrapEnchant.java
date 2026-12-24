// Decompiled with: FernFlower
// Class Version: 8
package org.infusedpvp.enchants.enchant.weapons;

import com.rit.sucy.EnchantmentAPI;
import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(
        maxLevel = 3,
        description = "A chance to give a longer lasting buffed slowness effect. More resilient against metaphysical."
)
public class TitanTrapEnchant extends InfusedEnchant implements Listener {
  private final DecimalFormat df = new DecimalFormat("#.##");

  public TitanTrapEnchant() {
    super("Titan Trap", MaterialList.SWORD);
    this.stacks = false;
  }

  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (user instanceof Player) {
      if (target instanceof Player) {
        double chance = 0.5D * (double)enchantLevel;
        double durationTicks = 35 + enchantLevel * 10;
        Player ptarget = (Player)target;
        if (RandomUtil.getChance(chance)) {
          if (target.hasMetadata("metaphysicalEnchant")) {
            int metaphysicalLevel = target.getMetadata("metaphysicalEnchant").get(0).asInt();
            double metaphysicalChance = (double)metaphysicalLevel * 0.025D;
            if (RandomUtil.getChance(metaphysicalChance)) {
              ptarget.sendMessage(Enchants.prefix("&c&l* {0} &7has been blocked due to your &fMetaphysical&7!", this.enchantName));
              return;
            }
          }

          if (target.hasMetadata("HmetaphysicalEnchant")) {
            int HmetaphysicalLevel = target.getMetadata("HmetaphysicalEnchant").get(0).asInt();
            double HmetaphysicalChance = (double)HmetaphysicalLevel * 0.065D;
            if (RandomUtil.getChance(HmetaphysicalChance)) {
              ptarget.sendMessage(Enchants.prefix("&c&l* {0} &7has been blocked due to your &fPolymorphic Metaphysical&7!", this.enchantName));
              return;
            }
          }

          ptarget.setWalkSpeed(0.001F);
          ptarget.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, (int)durationTicks, 128), true);
          Location location = ptarget.getEyeLocation();
          Material typeItWas = location.getBlock().getType();
          List<Player> players = ptarget.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter((ent) -> ent instanceof Player).map((ent) -> (Player)ent).collect(Collectors.toList());
          players.add(ptarget);

          for(Player near : players) {
            near.sendBlockChange(location, Material.STATIONARY_WATER, (byte)0);
          }

          ptarget.playSound(ptarget.getLocation(), Sound.WATER, 10.0F, 1.1F);
          ptarget.sendMessage(Enchants.prefix("&c&l* {0} &7for &f" + this.df.format(durationTicks / 20.0D) + "s&7!", this.enchantName));
          RunnableBuilder.bind(() -> {
            ptarget.setWalkSpeed(0.2F);
            ptarget.sendMessage(Enchants.prefix("&c&l* {0} &7You have been freed!", this.enchantName));

            for(Player tar : players) {
              tar.sendBlockChange(location, typeItWas, (byte)0);
            }

            players.clear();
          }).runSyncLater((long)durationTicks);
          IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 12.0D, StringUtil.color("&3&l* TITAN TRAP &7[" + durationTicks / 20.0D + "s] &3&l*"));
        }
      }
    }
  }

  public boolean canEnchantOnto(ItemStack item) {
    return super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Trap") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.TRAP.getEnchant(), -1) >= 3;
  }

  public InfusedEnchant getRequirement() {
    return EnchantType.TRAP.getEnchant();
  }
}
 