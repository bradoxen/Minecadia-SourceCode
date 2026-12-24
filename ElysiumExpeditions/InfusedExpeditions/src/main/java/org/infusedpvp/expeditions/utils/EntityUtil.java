package org.infusedpvp.expeditions.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityTypes;
import net.minecraft.server.v1_8_R3.PathfinderGoalSelector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class EntityUtil {
  private static final Field b = ReflectionUtil.getPrivateField("b", PathfinderGoalSelector.class);
  
  private static final Field c = ReflectionUtil.getPrivateField("c", PathfinderGoalSelector.class);
  
  public static void clearPathfinderGoals(EntityInsentient entity) {
    PathfinderGoalSelector goalSelector = entity.goalSelector;
    PathfinderGoalSelector targetSelector = entity.targetSelector;
    try {
      List<?> goalB = (List)b.get(goalSelector);
      List<?> goalC = (List)c.get(goalSelector);
      List<?> targetB = (List)b.get(targetSelector);
      List<?> targetC = (List)c.get(targetSelector);
      goalB.clear();
      goalC.clear();
      targetB.clear();
      targetC.clear();
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    } 
  }
  
  public static void registerEntity(String name, int id, Class<? extends EntityInsentient> customClass) {
    try {
      List<Map<?, ?>> dataMap = new ArrayList<>();
      for (Field f : EntityTypes.class.getDeclaredFields()) {
        if (f.getType().getSimpleName().equals(Map.class.getSimpleName())) {
          f.setAccessible(true);
          dataMap.add((Map<?, ?>)f.get(null));
        } 
      } 
      if (dataMap.get(2).containsKey(id)) {
        dataMap.get(0).remove(name);
        dataMap.get(2).remove(id);
      } 
      Method method = EntityTypes.class.getDeclaredMethod("a", Class.class, String.class, int.class);
      method.setAccessible(true);
      method.invoke(null, customClass, name, id);
    } catch (Exception e) {
      e.printStackTrace();
    } 
  }
  
  public static void pushAwayEntity(LivingEntity attacker, Entity entity, double speed) {
    Vector unitVector = entity.getLocation().toVector().subtract(attacker.getLocation().toVector()).normalize();
    entity.setVelocity(unitVector.multiply(speed));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */