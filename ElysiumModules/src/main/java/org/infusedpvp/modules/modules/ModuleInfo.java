package org.infusedpvp.modules.modules;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.bukkit.Material;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ModuleInfo {
  String getInternalName() default "???";
  
  String getDescription() default "???";
  
  Material getItem() default Material.STAINED_GLASS_PANE;
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */