package org.infusedpvp.expeditions.struct.mobs.impl.tiertwo;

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
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.ability.MonstrousLeapAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.nms.LeapingArachne;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class LeapingArachneMob extends ExpeditionMob {
  public LeapingArachneMob() {
    super("Leaping Arachne", ExpeditionTier.EXPEDITION_TIER_II, ChatColor.RED, 125.0D);
    EntityUtil.registerEntity("LeapingArachne", 52, LeapingArachne.class);
    addAbility(new MonstrousLeapAbility());
    setSlot(14);
  }
  
  public String getDescription() {
    return "This spider loves to trap players in its webs.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDU5NzZmZTMyZmM1ZDEwNTg5ZGZhODhkMDM2M2FkYmM5ODJlYjM1ZjhjZmNkMGUwYzg5M2E2MDk5NjY1YTg3NyJ9fX0=");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    LeapingArachne leapingArachne = new LeapingArachne(worldServer);
    leapingArachne.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(leapingArachne, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)leapingArachne.getBukkitEntity();
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    setFlags(bukkitEntity);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(20, 40);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */