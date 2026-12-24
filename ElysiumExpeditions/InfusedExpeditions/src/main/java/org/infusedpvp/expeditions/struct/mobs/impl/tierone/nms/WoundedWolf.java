package org.infusedpvp.expeditions.struct.mobs.impl.tierone.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityWolf;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomStroll;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.pathfinder.PathfinderCustomMeleeAttack;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class WoundedWolf extends EntityWolf {
  public WoundedWolf(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    setAngry(true);
    this.goalSelector.a(1, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 20.0F));
    this.goalSelector.a(2, new PathfinderCustomMeleeAttack(this, EntityHuman.class, 1.0D, true, 5.0D, 5));
    this.goalSelector.a(3, new PathfinderGoalRandomStroll(this, 2.0D));
    this.targetSelector.a(1, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */