package org.infusedpvp.expeditions.struct.mobs.impl.tierfour.nms;

import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntitySquid;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_8_R3.PathfinderGoalRandomLookaround;
import net.minecraft.server.v1_8_R3.World;
import org.infusedpvp.expeditions.utils.EntityUtil;

public class UnderdevelopedKraken extends EntitySquid {
  public UnderdevelopedKraken(World world) {
    super(world);
    EntityUtil.clearPathfinderGoals(this);
    this.goalSelector.a(1, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, 16.0F));
    this.goalSelector.a(2, new PathfinderGoalRandomLookaround(this));
    getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.1D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */