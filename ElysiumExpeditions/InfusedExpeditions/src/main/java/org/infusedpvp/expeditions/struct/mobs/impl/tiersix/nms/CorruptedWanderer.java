package org.infusedpvp.expeditions.struct.mobs.impl.tiersix.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityEnderman;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomMeleeAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class CorruptedWanderer extends EntityEnderman {
  public CorruptedWanderer(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    this.goalSelector.a(1, new PathfinderGoalFloat(this));
    this.goalSelector.a(4, new PathfinderGoalRandomStroll(this, 1.0D));
    this.goalSelector.a(6, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(6, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(9, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, false, 30.0D, 12));
    this.targetSelector.a(1, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */