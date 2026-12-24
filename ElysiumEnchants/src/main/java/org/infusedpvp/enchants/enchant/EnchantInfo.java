package org.infusedpvp.enchants.enchant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface EnchantInfo {
  boolean expeditionEnchant() default false;
  
  String description() default "Cool Enchant!";
  
  int maxLevel() default 1;
  
  boolean isDamageIndicator() default false;
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */