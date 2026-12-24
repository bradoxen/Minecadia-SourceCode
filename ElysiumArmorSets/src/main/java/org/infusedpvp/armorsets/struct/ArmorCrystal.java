package org.infusedpvp.armorsets.struct;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ArmorCrystal {
  String name() default "???";
  
  String[] lore() default {"???"};
  
  double incoming() default 0.0D;
  
  double outgoing() default 0.0D;
  
  double abilityChance() default 0.0D;
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */