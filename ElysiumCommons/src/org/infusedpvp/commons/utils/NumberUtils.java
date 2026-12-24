package org.infusedpvp.commons.utils;

import java.util.concurrent.ThreadLocalRandom;

public class NumberUtils {
    public NumberUtils() {
    }

    public static String format(double number, org.infusedpvp.commons.utils.DecimalFormatType type) {
        return type.getFormat().format(number);
    }

    public static String formatMoney(double number) {
        return format(number, org.infusedpvp.commons.utils.DecimalFormatType.MONEY);
    }

    public static String formatSeconds(double number) {
        return format(number, org.infusedpvp.commons.utils.DecimalFormatType.SECONDS);
    }

    public static Long parseLongOrNull(String val) {
        try {
            return Long.parseLong(val);
        } catch (Exception var2) {
            return null;
        }
    }

    public static Integer parseIntOrNull(String val) {
        try {
            return Integer.parseInt(val);
        } catch (Exception var2) {
            return null;
        }
    }

    public static Double parseDoubleOrNull(String val) {
        try {
            return Double.parseDouble(val);
        } catch (Exception var2) {
            return null;
        }
    }

    public static Float parseFloatOrNull(String val) {
        try {
            return Float.parseFloat(val);
        } catch (Exception var2) {
            return null;
        }
    }

    public static Number parseNumberOrNull(String val) {
        Integer found = parseIntOrNull(val);
        if (found != null) {
            return found;
        } else {
            Long longFound = parseLongOrNull(val);
            if (longFound != null) {
                return longFound;
            } else {
                Double doubleFound = parseDoubleOrNull(val);
                if (doubleFound != null) {
                    return doubleFound;
                } else {
                    Float floatFound = parseFloatOrNull(val);
                    return floatFound;
                }
            }
        }
    }

    public static int roundWithChance(double val) {
        int valMag = (int)val;
        double chanceRound = val - (double)valMag;
        return ThreadLocalRandom.current().nextDouble() < chanceRound ? valMag + 1 : valMag;
    }
}
