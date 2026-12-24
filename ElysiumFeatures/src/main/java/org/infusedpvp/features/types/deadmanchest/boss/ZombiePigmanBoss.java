package org.infusedpvp.features.types.deadmanchest.boss;

import com.massivecraft.factions.util.CC;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityPigZombie;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalHurtByTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeaturesPlugin;

public class ZombiePigmanBoss implements Boss {
    private static final int MAX_HEALTH = 3000;

    private ConquestZombiePigman conquestZombiePigman;

    private LivingEntity bukkitEntity;

    private boolean dead;

    private long lastAttackTime;

    static {
        EntityUtil.registerEntity("ConquestZombiePigman", 57, ConquestZombiePigman.class);
    }

    public ZombiePigmanBoss(Location location) {
        respawn(location);
    }

    public String getDisplayName() {
        return "&c&lZombie Pigman";
    }

    public void respawn(Location location) {
        WorldServer worldServer = ((CraftWorld) location.getWorld()).getHandle();
        ConquestZombiePigman pigman = new ConquestZombiePigman(worldServer);
        pigman.setLocation(location.getBlockX() + 0.5D, location.getY(), location.getBlockZ() + 0.5D, location.getYaw(), location.getPitch());
        ((CraftWorld) location.getWorld()).getHandle().addEntity(pigman, CreatureSpawnEvent.SpawnReason.CUSTOM);
        this.conquestZombiePigman = pigman;
        this.bukkitEntity = (LivingEntity) this.conquestZombiePigman.getBukkitEntity();
        EntityEquipment equipment = getBukkitEntity().getEquipment();
        equipment.setHelmet(new ItemBuilder(Material.GOLD_HELMET).enchantment(Enchantment.DURABILITY, 5));
        equipment.setChestplate(new ItemBuilder(Material.GOLD_CHESTPLATE).enchantment(Enchantment.DURABILITY, 5));
        equipment.setLeggings(new ItemBuilder(Material.GOLD_LEGGINGS).enchantment(Enchantment.DURABILITY, 5));
        equipment.setBoots(new ItemBuilder(Material.GOLD_BOOTS).enchantment(Enchantment.DURABILITY, 5));
        equipment.setHelmetDropChance(0.0F);
        equipment.setChestplateDropChance(0.0F);
        equipment.setLeggingsDropChance(0.0F);
        equipment.setBootsDropChance(0.0F);
        setFlags(getBukkitEntity());
    }

    public void redoHoloLines() {
        LivingEntity bukkitEntity = getBukkitEntity();
    }

    public void remove() {
        this.dead = true;
        if (this.bukkitEntity != null)
            this.bukkitEntity.remove();
    }

    public void setFlags(LivingEntity bukkitEntity) {
        bukkitEntity.setMetadata("summoned_mob", new FixedMetadataValue(FeaturesPlugin.getInstance(), this));
        bukkitEntity.setMetadata("boss", new FixedMetadataValue(FeaturesPlugin.getInstance(), this));
        bukkitEntity.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(FeaturesPlugin.getInstance(), this));
        bukkitEntity.setMetadata("SKIP_CLEANUP", new FixedMetadataValue(FeaturesPlugin.getInstance(), this));
        bukkitEntity.setMaxHealth(3000.0D);
        bukkitEntity.setCustomName(CC.translate(getDisplayName()));
        bukkitEntity.setHealth(bukkitEntity.getMaxHealth());
        bukkitEntity.setNoDamageTicks(0);
        bukkitEntity.setCanPickupItems(false);
        bukkitEntity.setRemoveWhenFarAway(false);
        bukkitEntity.setCustomNameVisible(true);
    }

    public ConquestZombiePigman getConquestZombiePigman() {
        return this.conquestZombiePigman;
    }

    public LivingEntity getBukkitEntity() {
        return this.bukkitEntity;
    }

    public boolean isDead() {
        return this.dead;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

    public long getLastAttackTime() {
        return this.lastAttackTime;
    }

    public void setLastAttackTime(long lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

    public static class ConquestZombiePigman extends EntityPigZombie {
        public ConquestZombiePigman(World world) {
            super(world);
            setBaby(true);
            EntityUtil.clearPathfinderGoals(this);
            this.goalSelector.a(0, new PathfinderGoalFloat(this));
            this.goalSelector.a(4, new PathfinderGoalRandomStroll(this, 1.0D));
            this.goalSelector.a(8, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 6.0F));
            this.goalSelector.a(4, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, true, 10.0D, 10));
            this.targetSelector.a(1, new PathfinderGoalHurtByTarget(this, true, new Class<?>[0]));
            this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
            getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).setValue(50.0D);
            getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.3D);
        }
    }
}


