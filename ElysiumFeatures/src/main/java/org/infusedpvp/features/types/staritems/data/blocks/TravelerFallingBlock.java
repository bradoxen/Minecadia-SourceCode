package org.infusedpvp.features.types.staritems.data.blocks;

import java.util.List;

import net.minecraft.server.v1_8_R3.Block;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityFallingBlock;
import net.minecraft.server.v1_8_R3.IBlockData;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;

public class TravelerFallingBlock extends EntityFallingBlock {
    private final Player spawner;

    public TravelerFallingBlock(Player spawner, World world, double x, double y, double z, IBlockData blockData) {
        super(world, x, y, z, blockData);
        this.spawner = spawner;
        this.ticksLived = 1;
        this.dropItem = false;
    }

    public void t_() {
        super.t_();
        if (this.onGround) {
            this.world.getWorld().playEffect(getBukkitEntity().getLocation(), Effect.STEP_SOUND, Block.getId(getBlock().getBlock()));
            List<Entity> entityList = this.world.getEntities(this, getBoundingBox().grow(0.5D, 0.5D, 0.5D));
            for (Entity entity : entityList) {
                if (entity instanceof net.minecraft.server.v1_8_R3.EntityHuman) {
                    CraftPlayer craftPlayer = (CraftPlayer) entity.getBukkitEntity();
                    if (craftPlayer.getPlayer().equals(this.spawner))
                        continue;
                    if (!LocUtil.canPvp(craftPlayer.getPlayer(), craftPlayer.getLocation()))
                        continue;
                    if (craftPlayer.hasMetadata("vanish") || craftPlayer.getGameMode() != GameMode.SURVIVAL)
                        continue;
                    if (FactionUtil.isAlly(this.spawner, craftPlayer))
                        continue;
                    craftPlayer.playSound(craftPlayer.getLocation(), Sound.ZOMBIE_WOODBREAK, 1.0F, 1.0F);
                    craftPlayer.getPlayer().damage(0.0D);
                    int damageAmount = 2;
                    double currentHealth = craftPlayer.getHealth();
                    double newHealth = Math.max(currentHealth - damageAmount, 2.0D);
                    craftPlayer.setHealth(newHealth);
                }
            }
            die();
        }
    }
}


