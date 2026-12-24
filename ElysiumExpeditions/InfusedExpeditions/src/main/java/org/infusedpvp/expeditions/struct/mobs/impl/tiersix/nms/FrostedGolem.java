package org.infusedpvp.expeditions.struct.mobs.impl.tiersix.nms;

import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntitySnowman;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomArrowAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class FrostedGolem extends EntitySnowman {
  public FrostedGolem(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    this.goalSelector.a(1, new PathfinderGoalFloat(this));
    this.goalSelector.a(4, new PathfinderGoalRandomStroll(this, 1.0D));
    this.goalSelector.a(6, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(6, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(9, new PathfinderCustomArrowAttack(this, 1.5D, 18, 16.0F));
    this.targetSelector.a(1, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */