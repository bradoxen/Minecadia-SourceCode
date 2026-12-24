package org.infusedpvp.factionextras.feature.genbucket.struct;

import org.bukkit.Location;
import org.bukkit.block.BlockFace;

public enum GenBucketDirection {
    V_U(BlockFace.UP),
    V_D(BlockFace.DOWN),
    H_N(BlockFace.NORTH),
    H_S(BlockFace.SOUTH),
    H_E(BlockFace.EAST),
    H_W(BlockFace.WEST);

    private final BlockFace value;

    GenBucketDirection(BlockFace value) {
        this.value = value;
    }

    public static GenBucketDirection parseFromBlockFace(BlockFace blockFace) {
        switch (blockFace) {
            case UP: {
                return GenBucketDirection.V_U;
            }
            case DOWN: {
                return GenBucketDirection.V_D;
            }
            case NORTH: {
                return GenBucketDirection.H_N;
            }
            case SOUTH: {
                return GenBucketDirection.H_S;
            }
            case EAST: {
                return GenBucketDirection.H_E;
            }
            case WEST: {
                return GenBucketDirection.H_W;
            }
            default: {
                return null;
            }
        }
    }

    public BlockFace getDirection() {
        return this.value;
    }

    public Location setupNext(Location in) {
        switch (this) {
            case H_E: {
                in.add(1.0, 0.0, 0.0);
                return in;
            }
            case H_N: {
                in.subtract(0.0, 0.0, 1.0);
                return in;
            }
            case H_S: {
                in.add(0.0, 0.0, 1.0);
                return in;
            }
            case H_W: {
                in.subtract(1.0, 0.0, 0.0);
                return in;
            }
            case V_D: {
                in.subtract(0.0, 1.0, 0.0);
                return in;
            }
            case V_U: {
                in.add(0.0, 1.0, 0.0);
                return in;
            }
        }
        return in;
    }
}