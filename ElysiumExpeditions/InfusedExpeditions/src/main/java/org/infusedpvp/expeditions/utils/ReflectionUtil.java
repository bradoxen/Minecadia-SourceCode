package org.infusedpvp.expeditions.utils;

import java.lang.reflect.Field;

public class ReflectionUtil {
  public static Field getPrivateField(String name, Class<?> clazz) {
    try {
      Field field = clazz.getDeclaredField(name);
      field.setAccessible(true);
      return field;
    } catch (NoSuchFieldException ex) {
      ex.printStackTrace();
      return null;
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */