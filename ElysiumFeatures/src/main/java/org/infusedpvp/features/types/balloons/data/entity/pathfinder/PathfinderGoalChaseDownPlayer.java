package org.infusedpvp.features.types.balloons.data.entity.pathfinder;

import net.minecraft.server.v1_8_R3.EntityWither;
import net.minecraft.server.v1_8_R3.Navigation;
import net.minecraft.server.v1_8_R3.PathfinderGoal;
import org.bukkit.entity.Player;

public class PathfinderGoalChaseDownPlayer extends PathfinderGoal {
    private Player target;

    private EntityWither wither;

    private Navigation navigation;

    public void setTarget(Player target) {
        this.target = target;
    }

    public void setWither(EntityWither wither) {
        this.wither = wither;
    }

    public void setNavigation(Navigation navigation) {
        this.navigation = navigation;
    }

    public Player getTarget() {
        return this.target;
    }

    public EntityWither getWither() {
        return this.wither;
    }

    public Navigation getNavigation() {
        return this.navigation;
    }

    public PathfinderGoalChaseDownPlayer(EntityWither wither, Player target) {
        this.wither = wither;
        this.target = target;
        this.navigation = (Navigation) wither.getNavigation();
    }

    public boolean a() {
        return !this.target.isDead();
    }

    public boolean b() {
        return !this.navigation.m();
    }

    public void c() {
        this.navigation.a(this.target.getLocation().getX(), this.target.getLocation().getY(), this.target.getLocation().getZ(), 0.9D);
    }
}


