package org.infusedpvp.factionextras.util.nms.struct;

public enum Direction {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    EAST(1, 0, 0),
    WEST(-1, 0, 0);

    private final int xShift;
    private final int yShift;
    private final int zShift;

    Direction(int xShift, int yShift, int zShift) {
        this.xShift = xShift;
        this.yShift = yShift;
        this.zShift = zShift;
    }

    public static Direction fromOrdinal(int ordinal) {
        return values()[Math.abs(ordinal % (values()).length)];
    }

    public int getXShift() {
        return this.xShift;
    }

    public int getYShift() {
        return this.yShift;
    }

    public int getZShift() {
        return this.zShift;
    }
}