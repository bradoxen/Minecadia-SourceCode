package org.infusedpvp.features.types.balloons.data.entity;

import com.massivecraft.factions.util.CC;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.data.entity.pathfinder.PathfinderGoalChaseDownPlayer;
import org.infusedpvp.features.types.deadmanchest.boss.EntityUtil;

public class VoidBalloonWither extends EntityWither {
    private final Player target;

    public VoidBalloonWither(Player target) {
        super((((CraftPlayer) target).getHandle()).world);
        this.target = target;

        EntityUtil.clearPathfinderGoals(this);

        this.goalSelector.a(0, new PathfinderGoalChaseDownPlayer(this, target));
        this.goalSelector.a(1, new PathfinderGoalArrowAttack(this, 1.0D, 40, 20.0F));

        setLocation(target.getLocation().getX(), target.getLocation().getY(), target.getLocation().getZ(), target.getLocation().getYaw(), target.getLocation().getPitch());
        setCustomNameVisible(true);
        setCustomName(CC.translate("&c&l" + target.getName() + "'s Attached Wither"));

        getBukkitEntity().setMetadata("boss", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void spawn() {
        ((CraftPlayer) this.target).getHandle().getWorld().addEntity(this, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }

    public void destroy() {
        die();
    }

    public boolean isInvulnerable(DamageSource source) {
        return true;
    }
}


 