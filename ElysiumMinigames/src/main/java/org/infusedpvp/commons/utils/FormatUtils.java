package org.infusedpvp.commons.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class FormatUtils {
   private static final DecimalFormat df = new DecimalFormat("#.##");

   public static String formatMoney(double number) {
      return df.format(number);
   }

   public static String formatMoneySymbol(double amount) {
      if (amount < 1000.0D) {
         return String.format("%s", df.format(amount));
      } else {
         String symbol = "K";
         double divisorOne = 100.0D;
         double divisorTwo = 10.0D;
         if (amount >= 1.0E12D) {
            symbol = "Trill";
            divisorOne = 1.0E8D;
            divisorTwo = 10000.0D;
         } else if (amount >= 1.0E9D) {
            symbol = "Bill";
            divisorOne = 1000000.0D;
            divisorTwo = 1000.0D;
         } else if (amount >= 1000000.0D) {
            symbol = "Mill";
            divisorOne = 10000.0D;
            divisorTwo = 100.0D;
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
