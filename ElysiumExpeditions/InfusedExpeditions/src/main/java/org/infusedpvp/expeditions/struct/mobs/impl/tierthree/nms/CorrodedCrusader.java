package org.infusedpvp.expeditions.struct.mobs.impl.tierthree.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntitySkeleton;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoalHurtByTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomMeleeAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class CorrodedCrusader extends EntitySkeleton {
  public CorrodedCrusader(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    setSkeletonType(1);
    this.goalSelector.a(1, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(2, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(3, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, false, 10.0D, 10));
    this.targetSelector.a(1, new PathfinderGoalHurtByTarget(this, false, new Class<?>[0]));
    this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
    getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.2D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */