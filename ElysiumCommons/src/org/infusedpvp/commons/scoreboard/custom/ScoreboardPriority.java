
package org.infusedpvp.commons.scoreboard.custom;

public enum ScoreboardPriority {
    HIGHEST(4),
    HIGH(3),
    MEDIUM(2),
    LOW(1),
    LOWEST(0);

    private final int priority;

    private ScoreboardPriority(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return this.priority;
    }
}
