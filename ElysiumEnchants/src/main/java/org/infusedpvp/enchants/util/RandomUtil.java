package org.infusedpvp.enchants.util;

import java.util.Random;

public class RandomUtil {
  public static Random RANDOM = new Random();
  
  public static int getRandInt(int min, int max) throws IllegalArgumentException {
    if (min == max)
      return min; 
    return RANDOM.nextInt(max - min + 1) + min;
  }
  
  public static double getRandDouble(double min, double max) throws IllegalArgumentException {
    if (min == max)
      return min; 
    return RANDOM.nextDouble() * (max - min) + min;
  }
  
  public static boolean getChance(double chance) {
    return (chance >= 100.0D || chance >= getRandDouble(0.0D, 100.0D));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */