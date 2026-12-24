package org.infusedpvp.features.types.disguise.util;

import org.apache.commons.lang.time.DurationFormatUtils;

public class TimeFormatUtil {
    public static String getRemaining(long millis) {
        return DurationFormatUtils.formatDuration(millis, "m:ss");
    }
}


