package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.RotAndDecayTask;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 10, description = "Decay the world around you, increasingly damage the health and durability of enemies standing on the decay blocks, dealing massive damage on impact")
public class RotAndDecayEnchant extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns = new HashMap<>();

  public RotAndDecayEnchant() {
    super("Rot And Decay", MaterialList.LEGGINGS);
  }

  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if (!(user instanceof Player) && !(target instanceof Player))
      return;
    double chance = enchantLevel * 0.35D;
    if (!RandomUtil.getChance(chance))
      return;
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return;
    if (user instanceof Player) {
      new RotAndDecayTask((Player)user).runTaskTimer(Enchants.getInstance(), 0L, 2L);
      this.cooldowns.put(user.getUniqueId(), new Cooldown(240L));
    }
  }

  private boolean isValid(Block block) {
    return (block.getType() != Material.AIR && !block.getType().isSolid() && !block.getType().name().contains("SIGN"));
  }

  private Set<Vector> getVectors(Player player, int radius) {
    Location center = player.getLocation().clone();
    Set<Vector> vectors = new HashSet<>();
    int cx = center.getBlockX(), cz = center.getBlockZ();
    int radiusSquared = radius * radius;
    for (int x = cx - radius; x <= cx + radius; x++) {
      for (int z = cz - radius; z <= cz + radius; z++) {
        if ((cx - x) * (cx - x) + (cz - z) * (cz - z) <= radiusSquared) {
          Location location = new Location(player.getWorld(), x, 0.0D, z);
          location.setY(getHighestY(location.getWorld(), x, z, center.getBlockY() + 3));
          if (isValid(location.getBlock()))
            vectors.add(location.getBlock().getLocation().toVector());
        }
      }
    }
    return vectors;
  }

  private int getHighestY(World world, int x, int z, int startingY) {
    int i = startingY;
    while (i > 0) {
      Location location = new Location(world, x, i, z);
      Material material = location.getBlock().getType();
      if (material != Material.AIR && material.isSolid() && !material.name().contains("SIGN"))
        return i;
      i--;
    }
    return i;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */