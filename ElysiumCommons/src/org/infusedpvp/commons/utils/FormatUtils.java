package org.infusedpvp.commons.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class FormatUtils {
    private static final DecimalFormat df = new DecimalFormat("#.##");

    public FormatUtils() {
    }

    public static String formatMoney(double number) {
        return df.format(number);
    }

    public static String formatMoneySymbol(double amount) {
        if (amount < 1000.0) {
            return String.format("%s", df.format(amount));
        } else {
            String symbol = "K";
            double divisorOne = 100.0;
            double divisorTwo = 10.0;
            if (amount >= 1.0E12) {
                symbol = "Trill";
                divisorOne = 1.0E8;
                divisorTwo = 10000.0;
            } else if (amount >= 1.0E9) {
                symbol = "Bill";
                divisorOne = 1000000.0;
                divisorTwo = 1000.0;
            } else if (amount >= 1000000.0) {
                symbol = "Mill";
                divisorOne = 10000.0;
                divisorTwo = 100.0;
            }

            double clean = amount / divisorOne / divisorTwo;
            return String.format("%s%s", df.format(clean), symbol);
        }
    }

    public static String insertCommas(BigDecimal number) {
        DecimalFormat df = new DecimalFormat("#,##0");
        return df.format(number);
    }

    public static String insertCommas(String number) {
        try {
            return insertCommas(new BigDecimal(number));
        } catch (Exception var2) {
            return number;
        }
    }
}
