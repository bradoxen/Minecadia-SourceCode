package org.infusedpvp.expeditions.pathfinder;

import com.google.common.base.Predicate;
import java.util.List;
import net.minecraft.server.v1_8_R3.AttributeInstance;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.PathfinderGoal;
import net.minecraft.server.v1_8_R3.PathfinderGoalNearestAttackableTarget;
import net.minecraft.server.v1_8_R3.PathfinderGoalTarget;
import net.minecraft.server.v1_8_R3.ScoreboardTeamBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.event.entity.EntityTargetEvent;

public class PathfinderCustomNearestPlayer extends PathfinderGoal {
  private static final Logger a = LogManager.getLogger();
  
  private final EntityInsentient b;
  
  private final Predicate<Entity> c;
  
  private final PathfinderGoalNearestAttackableTarget.DistanceComparator d;
  
  private EntityLiving e;
  
  public PathfinderCustomNearestPlayer(EntityInsentient entityinsentient) {
    this.b = entityinsentient;
    if (entityinsentient instanceof net.minecraft.server.v1_8_R3.EntityCreature)
      a.warn("Use NearestAttackableTargetGoal.class for PathfinderMob mobs!"); 
    this.c = new Predicate() {
        public boolean a(Entity entity) {
          if (!(entity instanceof EntityHuman))
            return false; 
          if (((EntityHuman)entity).abilities.isInvulnerable)
            return false; 
          double d0 = PathfinderCustomNearestPlayer.this.f();
          if (entity.isSneaking())
            d0 *= 0.800000011920929D; 
          if (entity.isInvisible()) {
            float f = ((EntityHuman)entity).bY();
            if (f < 0.1F)
              f = 0.1F; 
            d0 *= (0.7F * f);
          } 
          return (entity.h(PathfinderCustomNearestPlayer.this.b) <= d0 * d0 && PathfinderGoalTarget.a(PathfinderCustomNearestPlayer.this.b, (EntityLiving)entity, false, true));
        }
        
        public boolean apply(Object object) {
          return a((Entity)object);
        }
      };
    this.d = new PathfinderGoalNearestAttackableTarget.DistanceComparator(entityinsentient);
  }
  
  public boolean a() {
    double d0 = f();
    List<EntityHuman> list = this.b.world.a(EntityHuman.class, this.b.getBoundingBox().grow(d0 * 2.0D, 4.0D, d0 * 2.0D), this.c);
    list.sort(this.d);
    if (list.isEmpty())
      return false; 
    this.e = list.get(0);
    return true;
  }
  
  public boolean b() {
    EntityLiving entityliving = this.b.getGoalTarget();
    if (entityliving == null)
      return false; 
    if (!entityliving.isAlive())
      return false; 
    if (entityliving instanceof EntityHuman && ((EntityHuman)entityliving).abilities.isInvulnerable)
      return false; 
    ScoreboardTeamBase scoreboardteambase = this.b.getScoreboardTeam();
    ScoreboardTeamBase scoreboardteambase2 = entityliving.getScoreboardTeam();
    if (scoreboardteambase != null && scoreboardteambase2 == scoreboardteambase)
      return false; 
    double d0 = f();
    return (this.b.h(entityliving) <= d0 * d0 && (!(entityliving instanceof EntityPlayer) || !((EntityPlayer)entityliving).playerInteractManager.isCreative()));
  }
  
  public void c() {
    this.b.setGoalTarget(this.e, EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true);
    super.c();
  }
  
  public void d() {
    this.b.setGoalTarget(null);
    super.c();
  }
  
  protected double f() {
    AttributeInstance attributeinstance = this.b.getAttributeInstance(GenericAttributes.FOLLOW_RANGE);
    return (attributeinstance == null) ? 16.0D : attributeinstance.getValue();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */