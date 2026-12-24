package org.infusedpvp.commons.utils;

import org.apache.commons.lang.time.DurationFormatUtils;

public final class FormatUtil {
    private static final String HOUR_FORMAT = "%02d:%02d:%02d";
    private static final String MINUTE_FORMAT = "%02d:%02d";
    private static final String TIME_UNTIL_PATTERN = "d'd'H'h'mm'm'";

    public static String millisToTimer(long millis) {
        long seconds = millis / 1000L;
        return seconds > 3600L ? String.format("%02d:%02d:%02d", seconds / 3600L, seconds % 3600L / 60L, seconds % 60L) : String.format("%02d:%02d", seconds / 60L, seconds % 60L);
    }

    public static String millisToRoundedTime(long millis, boolean formatBelow24) {
        if (millis > 86400000L) {
            return DurationFormatUtils.formatDuration(millis, "d'd'H'h'mm'm'");
        } else {
            return formatBelow24 ? millisToTimer(millis) : DurationFormatUtils.formatDuration(millis, "d'd'H'h'mm'm'");
        }
    }

    private FormatUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
