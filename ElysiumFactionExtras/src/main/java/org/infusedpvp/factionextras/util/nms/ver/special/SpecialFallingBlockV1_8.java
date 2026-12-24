package org.infusedpvp.factionextras.util.nms.ver.special;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.entity.FallingBlock;

import java.util.function.Consumer;

public class SpecialFallingBlockV1_8 extends EntityFallingBlock {
    private final IBlockData block;

    private final Consumer<FallingBlock> onLand;

    public SpecialFallingBlockV1_8(Location location, World world, double d0, double d1, double d2, IBlockData iblockdata, Consumer<FallingBlock> onLand) {
        super(location, world, d0, d1, d2, iblockdata);
        this.block = iblockdata;
        this.onLand = onLand;
    }

    public void die() {
        super.die();
    }

    public void t_() {
        Block block = this.block.getBlock();
        if (block.getMaterial() == Material.AIR) {
            die();
        } else {
            this.lastX = this.locX;
            this.lastY = this.locY;
            this.lastZ = this.locZ;
            this.motY -= 0.03999999910593033D;
            move(this.motX, this.motY, this.motZ);
            this.motX *= 0.9800000190734863D;
            this.motY *= 0.9800000190734863D;
            this.motZ *= 0.9800000190734863D;
            if (!this.world.isClientSide) {
                BlockPosition blockposition = new BlockPosition(this);
                if (this.onGround) {
                    this.motX *= 0.699999988079071D;
                    this.motZ *= 0.699999988079071D;
                    this.motY *= -0.5D;
                    if (this.world.getType(blockposition).getBlock() != Blocks.PISTON_EXTENSION) {
                        die();
                        this.onLand.accept((FallingBlock) getBukkitEntity());
                    }
                } else if ((this.ticksLived > 100 && (blockposition.getY() < 1 || blockposition.getY() > 256)) || this.ticksLived > 600) {
                    if (this.dropItem && this.world.getGameRules().getBoolean("doEntityDrops"))
                        a(new ItemStack(block, 1, block.getDropData(this.block)), 0.0F);
                    die();
                }
            }
        }
    }
}