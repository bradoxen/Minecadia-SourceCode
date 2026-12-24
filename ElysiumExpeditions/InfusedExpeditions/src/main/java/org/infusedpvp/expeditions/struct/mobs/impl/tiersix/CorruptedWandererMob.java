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
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.ability.PearlSpewAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.ability.TeleporterAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiersix.nms.CorruptedWanderer;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class CorruptedWandererMob extends ExpeditionMob {
  public CorruptedWandererMob() {
    super("Corrupted Wanderer", ExpeditionTier.EXPEDITION_TIER_VI, ChatColor.DARK_PURPLE, 200.0D);
    EntityUtil.registerEntity("CorruptedWanderer", 58, CorruptedWanderer.class);
    addAbility(new TeleporterAbility());
    addAbility(new PearlSpewAbility());
    setSlot(12);
  }
  
  public String getDescription() {
    return "This enderman controls all the enderpearls around you.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTIwYmFmMmVkN2YyMzI2ODAzMTY1YWQ4MDFmYzA1NmQwMDIyNDNiZThjY2YyZDg3ZWEyNmI5Yzc2ZGMzZmE2ZSJ9fX0=");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    CorruptedWanderer wanderer = new CorruptedWanderer(worldServer);
    wanderer.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(wanderer, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)wanderer.getBukkitEntity();
    setFlags(bukkitEntity);
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(45, 90);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */