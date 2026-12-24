package org.infusedpvp.expeditions.struct.mobs.impl.tierfour;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Skeleton;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfour.abilities.MonstrousLeapAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfour.abilities.RapidFireAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tierfour.nms.UndeadJockey;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class UndeadJockeyMob extends ExpeditionMob {
  public UndeadJockeyMob() {
    super("Undead Jockey", ExpeditionTier.EXPEDITION_TIER_IV, ChatColor.DARK_BLUE, 225.0D);
    EntityUtil.registerEntity("UndeadJockey", 52, UndeadJockey.class);
    addAbility(new RapidFireAbility());
    addAbility(new MonstrousLeapAbility());
    setSlot(12);
  }
  
  public String getDescription() {
    return "This undead spider has a trusty skeleton as it's sidekick.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjNmNWIwMjRhZGVhOGY5YTEzZDIzNDNmMzAwN2I5MmU3NTU0YmUyMGU4Mzc5N2ZiMTE5MWM3YWE5NTZjZjYyIn19fQ==");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    UndeadJockey jockey = new UndeadJockey(worldServer);
    jockey.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(jockey, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)jockey.getBukkitEntity();
    Skeleton skeleton = location.getWorld().spawn(location, Skeleton.class);
    skeleton.setSkeletonType(Skeleton.SkeletonType.WITHER);
    bukkitEntity.setPassenger(skeleton);
    skeleton.getEquipment().setItemInHand(new ItemBuilder(Material.IRON_SWORD).enchantment(Enchantment.DAMAGE_ALL, 5));
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    setFlags(bukkitEntity);
    setFlagsForRider(skeleton);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(30, 50);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */