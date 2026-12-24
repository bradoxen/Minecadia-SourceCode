package org.infusedpvp.expeditions.struct.mobs.impl.tierfive.nms;

import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityCreeper;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoalFloat;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalMeleeAttack;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.PathfinderGoalSwell;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class Kablooey extends EntityCreeper {
  public Kablooey(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    setPowered(true);
    this.goalSelector.a(1, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(1, new PathfinderGoalFloat(this));
    this.goalSelector.a(2, new PathfinderGoalSwell(this));
    this.goalSelector.a(3, new PathfinderGoalRandomLookaround(this));
    this.goalSelector.a(4, new PathfinderGoalMeleeAttack(this, EntityHuman.class, 2.0D, false));
    this.targetSelector.a(1, new PathfinderGoalNearestAttackableTarget(this, EntityHuman.class, true));
    getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.1D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */