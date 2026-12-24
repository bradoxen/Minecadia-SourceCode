package org.infusedpvp.features.utils;

import org.infusedpvp.commons.utils.DecimalFormatType;

public class NumberUtils {
    public static boolean isInt(String string) {
        try {
            Integer.parseInt(string);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static String formatMoney(double number) {
        return format(number, DecimalFormatType.MONEY);
    }

    public static String format(double number, DecimalFormatType type) {
        return type.getFormat().format(number);
    }

    public static int tryParseInt(String string) {
        try {
            return Integer.parseInt(string);
        } catch (Exception ex) {
            return -1;
        }
    }

    public static boolean isLong(String string) {
        try {
            Long.parseLong(string);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static long tryParseLong(String string) {
        try {
            return Long.parseLong(string);
        } catch (Exception ex) {
            return -1L;
        }
    }

    public static double tryParsedouble(String string) {
        try {
            return Double.parseDouble(string);
        } catch (Exception ex) {
            return -1.0D;
        }
    }

    public static boolean isDouble(String string) {
        try {
            Double.parseDouble(string);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}


 