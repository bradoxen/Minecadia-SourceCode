package org.infusedpvp.enchants.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberUtil {
  public static double round(double value, int places) {
    if (places < 0)
      throw new IllegalArgumentException("Decimal places must be non-negative"); 
    BigDecimal bd = BigDecimal.valueOf(value);
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */