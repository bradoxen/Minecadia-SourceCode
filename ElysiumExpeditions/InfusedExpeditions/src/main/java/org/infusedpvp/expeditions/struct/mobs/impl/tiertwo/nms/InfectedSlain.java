package org.infusedpvp.expeditions.struct.mobs.impl.tiertwo.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityZombie;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalHurtByTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomMeleeAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class InfectedSlain extends EntityZombie {
  public InfectedSlain(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    this.goalSelector.a(1, new PathfinderGoalFloat(this));
    this.goalSelector.a(4, new PathfinderGoalRandomStroll(this, 1.0D));
    this.goalSelector.a(6, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(6, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(9, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, false, 10.0D, 10));
    this.targetSelector.a(1, new PathfinderGoalHurtByTarget(this, false, new Class<?>[0]));
    this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */