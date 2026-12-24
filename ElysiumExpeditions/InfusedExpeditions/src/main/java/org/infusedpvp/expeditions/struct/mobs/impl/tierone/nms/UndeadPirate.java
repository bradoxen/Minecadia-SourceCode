package org.infusedpvp.expeditions.struct.mobs.impl.tierone.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntitySkeleton;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class UndeadPirate extends EntitySkeleton {
  public UndeadPirate(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    this.goalSelector.a(1, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 10.0F));
    this.targetSelector.a(1, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
    getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.1D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */