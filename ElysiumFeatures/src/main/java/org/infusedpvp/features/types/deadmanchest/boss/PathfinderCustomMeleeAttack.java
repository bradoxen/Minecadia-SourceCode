package org.infusedpvp.features.types.deadmanchest.boss;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.PathEntity;
import net.minecraft.server.v1_8_R3.PathfinderGoal;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.LivingEntity;

public class PathfinderCustomMeleeAttack extends PathfinderGoal {
    private final int cooldown;

    protected EntityCreature b;

    World a;

    int c;

    double d;

    boolean e;

    PathEntity f;

    Class<? extends Entity> g;

    private int h;

    private double i;

    private double j;

    private double k;

    private double damage;

    public PathfinderCustomMeleeAttack(EntityCreature paramEntityCreature, Class<? extends Entity> paramClass, double paramDouble, boolean paramBoolean, double damage, int cooldown) {
        this(paramEntityCreature, paramDouble, paramBoolean, damage, cooldown);
        this.g = paramClass;
    }

    public PathfinderCustomMeleeAttack(EntityCreature paramEntityCreature, double paramDouble, boolean paramBoolean, double damage, int cooldown) {
        this.damage = 5.0D;
        this.b = paramEntityCreature;
        this.a = paramEntityCreature.world;
        this.d = paramDouble;
        this.e = paramBoolean;
        this.damage = damage;
        this.cooldown = cooldown;
        a(3);
    }

    public boolean a() {
        EntityLiving localEntityLiving = this.b.getGoalTarget();
        if (localEntityLiving == null)
            return false;
        if (!localEntityLiving.isAlive())
            return false;
        this.f = this.b.getNavigation().a(localEntityLiving);
        return (this.f != null);
    }

    public boolean b() {
        EntityLiving localEntityLiving = this.b.getGoalTarget();
        if (localEntityLiving == null || !localEntityLiving.isAlive())
            return false;
        if (!this.e)
            return !this.b.getNavigation().m();
        return this.b.e(new BlockPosition(localEntityLiving));
    }

    public void c() {
        this.b.getNavigation().a(this.f, this.d);
        this.h = 0;
    }

    public void d() {
        this.b.getNavigation().n();
    }

    public void e() {
        EntityLiving localEntityLiving = this.b.getGoalTarget();
        this.b.getControllerLook().a(localEntityLiving, 30.0F, 30.0F);
        double d1 = this.b.e(localEntityLiving.locX, (localEntityLiving.getBoundingBox()).b, localEntityLiving.locZ);
        double d2 = a(localEntityLiving);
        this.h--;
        if ((this.e || this.b.getEntitySenses().a(localEntityLiving)) && this.h <= 0 && ((this.i == 0.0D && this.j == 0.0D && this.k == 0.0D) || localEntityLiving.e(this.i, this.j, this.k) >= 1.0D || this.b.bc().nextFloat() < 0.05F)) {
            this.i = localEntityLiving.locX;
            this.j = (localEntityLiving.getBoundingBox()).b;
            this.k = localEntityLiving.locZ;
            this.h = 4 + this.b.bc().nextInt(7);
            if (d1 > 1024.0D) {
                this.h += 10;
            } else if (d1 > 256.0D) {
                this.h += 5;
            }
            if (!this.b.getNavigation().a(localEntityLiving, this.d))
                this.h += 15;
        }
        this.c = Math.max(this.c - 1, 0);
        if (d1 <= d2 && this.c <= 0) {
            this.c = this.cooldown;
            if (this.b.bA() != null)
                this.b.bw();
            this.b.r(localEntityLiving);
            CraftEntity craftEntity = this.b.getBukkitEntity();
            LivingEntity targetBukkitEntity = (LivingEntity) localEntityLiving.getBukkitEntity();
            if (craftEntity != null && targetBukkitEntity != null)
                targetBukkitEntity.damage(this.damage, craftEntity);
        }
    }

    protected double a(EntityLiving paramEntityLiving) {
        return (this.b.width * 2.0F * this.b.width * 2.0F + paramEntityLiving.width);
    }
}


