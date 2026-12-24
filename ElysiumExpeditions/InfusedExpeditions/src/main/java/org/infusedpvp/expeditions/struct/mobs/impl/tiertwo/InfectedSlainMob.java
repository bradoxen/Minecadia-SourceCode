package org.infusedpvp.expeditions.struct.mobs.impl.tiertwo;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.ability.InfectedSlainInfectAbility;
import org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.nms.InfectedSlain;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class InfectedSlainMob extends ExpeditionMob {
  public InfectedSlainMob() {
    super("Infected Slain", ExpeditionTier.EXPEDITION_TIER_II, ChatColor.DARK_AQUA, 125.0D);
    EntityUtil.registerEntity("InfectedSlain", 54, InfectedSlain.class);
    addAbility(new InfectedSlainInfectAbility());
    setSlot(12);
  }
  
  public String getDescription() {
    return "This zombie is so infectious that each hit is almost a guaranteed infection.";
  }
  
  public ItemStack getDisplayStack() {
    return getSkull("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2FiNzc2Y2QzNTU1NGFjOGY1YmI1ZjljMGU2MDdlZDQwNzYzNjc0MjIzMjI3ZTBhZWJhNzVmMjczMGU3MTgzMCJ9fX0=");
  }
  
  public LivingEntity spawn(Location location) {
    WorldServer worldServer = ((CraftWorld)location.getWorld()).getHandle();
    InfectedSlain infectedSlain = new InfectedSlain(worldServer);
    infectedSlain.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
    ((CraftWorld)location.getWorld()).getHandle().addEntity(infectedSlain, CreatureSpawnEvent.SpawnReason.CUSTOM);
    LivingEntity bukkitEntity = (LivingEntity)infectedSlain.getBukkitEntity();
    bukkitEntity.getEquipment().setHelmet(new ItemBuilder(Material.SKULL_ITEM, (byte)SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2FiNzc2Y2QzNTU1NGFjOGY1YmI1ZjljMGU2MDdlZDQwNzYzNjc0MjIzMjI3ZTBhZWJhNzVmMjczMGU3MTgzMCJ9fX0="));
    bukkitEntity.getEquipment().setChestplate(new ItemBuilder(Material.LEATHER_CHESTPLATE).color(Color.BLUE));
    bukkitEntity.getEquipment().setLeggings(new ItemBuilder(Material.LEATHER_LEGGINGS).color(Color.BLUE));
    bukkitEntity.getEquipment().setBoots(new ItemBuilder(Material.LEATHER_BOOTS).color(Color.BLUE));
    bukkitEntity.getEquipment().setItemInHand(new ItemBuilder(Material.IRON_SWORD).enchantment(Enchantment.DAMAGE_ALL, 5));
    new MobHologramTask(this, bukkitEntity).runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 1L);
    setFlags(bukkitEntity);
    return bukkitEntity;
  }
  
  public int getExpGiven() {
    return RandomUtil.getRandInt(30, 40);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */