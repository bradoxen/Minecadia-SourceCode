package org.infusedpvp.expeditions.struct.mobs.impl.tierfive.nms;

import net.minecraft.server.v1_8_R3.EntityAnimal;
import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHorse;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.PathfinderGoalBreed;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalHurtByTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomMeleeAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class ShambledSteed extends EntityHorse {
  public ShambledSteed(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    setType(3);
    this.goalSelector.a(0, new PathfinderGoalFloat(this));
    this.goalSelector.a(2, new PathfinderGoalBreed(this, 1.0D));
    this.goalSelector.a(6, new PathfinderGoalRandomStroll(this, 0.7D));
    this.goalSelector.a(6, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 6.0F));
    this.goalSelector.a(7, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(8, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, false, 10.0D, 10));
    this.targetSelector.a(1, new PathfinderGoalHurtByTarget(this, false, new Class<?>[0]));
    this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */