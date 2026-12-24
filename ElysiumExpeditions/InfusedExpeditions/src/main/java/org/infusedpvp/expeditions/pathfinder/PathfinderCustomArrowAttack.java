package org.infusedpvp.expeditions.pathfinder;

import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.IRangedEntity;
import net.minecraft.server.v1_8_R3.MathHelper;
import net.minecraft.server.v1_8_R3.PathfinderGoal;
import org.infusedpvp.commons.utils.RandomUtil;

public class PathfinderCustomArrowAttack extends PathfinderGoal {
    private final EntityInsentient a;
    private final IRangedEntity b;
    private final double e;
    private final int g;
    private final int h;
    private final float i;
    private final float j;
    private EntityLiving c;
    private int d = -1;
    private int f;

    public PathfinderCustomArrowAttack(IRangedEntity var1, double var2, int var4, float var5) {
        this(var1, var2, var4, var4, var5);
    }

    public PathfinderCustomArrowAttack(IRangedEntity var1, double var2, int var4, int var5, float var6) {
        if (!(var1 instanceof EntityLiving)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.b = var1;
        this.a = (EntityInsentient) var1;
        this.e = var2;
        this.g = var4;
        this.h = var5;
        this.i = var6;
        this.j = var6 * var6;
        this.a(3);
    }

    public boolean a() {
        EntityLiving var1 = this.a.getGoalTarget();
        if (var1 == null) {
            return false;
        }

        this.c = var1;
        return true;
    }

    public boolean b() {
        return this.a() || !this.a.getNavigation().m();
    }

    public void d() {
        this.c = null;
        this.f = 0;
        this.d = -1;
    }

    public void e() {
        int d;
        double var1 = this.a.e(this.c.locX, this.c.getBoundingBox().b, this.c.locZ);
        boolean var2 = this.a.getEntitySenses().a(this.c);

        this.f = var2 ? this.f + 1 : 0;

        if (var1 <= (double)this.j && this.f >= 20) {
            this.a.getNavigation().n();
        } else {
            this.a.getNavigation().a(this.c, this.e);
        }

        this.a.getControllerLook().a(this.c, 30.0f, 30.0f);
        this.d = d = this.d - 1;

        if (d == 0) {
            if (var1 > (double)this.j || !var2) {
                return;
            }

            float var3 = MathHelper.sqrt(var1) / this.i;
            this.b.a(this.c, (float)RandomUtil.getRandDouble(0.7, 1.0));
            this.d = MathHelper.d(var3 * (float)(this.h - this.g) + (float)this.g);
        } else if (this.d < 0) {
            float var3 = MathHelper.sqrt(var1) / this.i;
            this.d = MathHelper.d(var3 * (float)(this.h - this.g) + (float)this.g);
        }
    }
}
