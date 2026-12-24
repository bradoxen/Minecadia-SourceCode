package org.infusedpvp.features.types.deadmanchest.boss;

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
    private static Field b;

    private static Field c;

    static {
        try {
            (b = PathfinderGoalSelector.class.getDeclaredField("b")).setAccessible(true);
            (c = PathfinderGoalSelector.class.getDeclaredField("c")).setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    public static void clearPathfinderGoals(EntityInsentient entity) {
        PathfinderGoalSelector goalSelector = entity.goalSelector;
        PathfinderGoalSelector targetSelector = entity.targetSelector;
        try {
            List<?> goalB = (List) b.get(goalSelector);
            List<?> goalC = (List) c.get(goalSelector);
            List<?> targetB = (List) b.get(targetSelector);
            List<?> targetC = (List) c.get(targetSelector);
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
                    dataMap.add((Map<?, ?>) f.get(null));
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


