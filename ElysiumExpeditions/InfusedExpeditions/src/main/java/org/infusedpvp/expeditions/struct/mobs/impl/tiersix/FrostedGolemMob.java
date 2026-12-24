package org.infusedpvp.expeditions.struct.mobs.impl.tiersix;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.ability.BurstFireAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.nms.FrostedGolem;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class FrostedGolemMob extends ExpeditionMob {
  public FrostedGolemMob() {
    super("Frosted Golem", ExpeditionTier.EXPEDITION_TIER_VI, ChatColor.WHITE, 125.0D);
    EntityUtil.registerEntity("FrostedGolem", 97, FrostedGolem.class);
    addAbility(new BurstFireAbility());
    setSlot(14);
  }
  
  public String getDescription() {
    return "The snowman from hell that somehow magically didn't melt.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmY0NmQ2NDhhOTFkNzAyY2Q3MTZmMGJlZmU4MWQwOTVmNGYyZjFkNzMwYjg5YzA1Yzc3MTQ2MjNkZTYxZDRhOSJ9fX0=");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    FrostedGolem golem = new FrostedGolem(worldServer);
    golem.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(golem, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)golem.getBukkitEntity();
    setFlags(bukkitEntity);
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(50, 100);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */