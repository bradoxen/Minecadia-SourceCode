
package org.infusedpvp.commons.scoreboard;

public enum AssembleStyle {
    KOHI(true, 15),
    VIPER(true, -1),
    MODERN(false, 1);

    private final boolean decending;
    private final int startNumber;

    private AssembleStyle(boolean decending, int startNumber) {
        this.decending = decending;
        this.startNumber = startNumber;
    }

    public boolean isDecending() {
        return this.decending;
    }

    public int getStartNumber() {
        return this.startNumber;
    }
}
