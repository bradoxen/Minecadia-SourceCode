package org.infusedpvp.expeditions.struct.mobs.impl.tierfive;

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
import org.infusedpvp.expeditions.struct.mobs.impl.tierfive.ability.RapidChargeAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfive.nms.ShambledSteed;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class ShambledSteedMob extends ExpeditionMob {
  public ShambledSteedMob() {
    super("Shambled Steed", ExpeditionTier.EXPEDITION_TIER_V, ChatColor.GRAY, 225.0D);
    EntityUtil.registerEntity("ShambledSteed", 100, ShambledSteed.class);
    addAbility(new RapidChargeAbility());
    setSlot(12);
  }
  
  public String getDescription() {
    return "A very untrusty steed that will charge you like a bull and deal mass damage.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDdlZmZjZTM1MTMyYzg2ZmY3MmJjYWU3N2RmYmIxZDIyNTg3ZTk0ZGYzY2JjMjU3MGVkMTdjZjg5NzNhIn19fQ==");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    ShambledSteed steed = new ShambledSteed(worldServer);
    steed.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(steed, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)steed.getBukkitEntity();
    setFlags(bukkitEntity);
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(40, 70);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */