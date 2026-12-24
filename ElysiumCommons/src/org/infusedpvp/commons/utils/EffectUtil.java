package org.infusedpvp.commons.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.task.EffectRestoreTask;

public class EffectUtil {
    public EffectUtil() {
    }

    public static void applyEffect(Player player, PotionEffect effect) {
        boolean canOverride = canOverrideLevel(player, effect);
        if (canOverride) {
            if (player.hasPotionEffect(effect.getType())) {
                player.getActivePotionEffects().stream().filter((potionEffect) -> {
                    return potionEffect.getType().getId() == effect.getType().getId();
                }).findFirst().ifPresent((temp) -> {
                    PotionEffect pre = new PotionEffect(temp.getType(), temp.getDuration(), temp.getAmplifier(), temp.isAmbient());
                    RunnableBuilder.bind(new EffectRestoreTask(player, pre)).runSyncLater((long)(effect.getDuration() - 5));
                });
            }

            player.addPotionEffect(effect, true);
        }

    }

    public static boolean canOverrideLevel(Player player, PotionEffect effect) {
        if (player.hasPotionEffect(effect.getType())) {
            PotionEffect before = (PotionEffect)player.getActivePotionEffects().stream().filter((potionEffect) -> {
                return potionEffect.getType().getId() == effect.getType().getId();
            }).findFirst().orElse((Object)null);
            if (before == null) {
                return true;
            } else {
                return before.getAmplifier() < effect.getAmplifier() || before.getAmplifier() == effect.getAmplifier() && before.getDuration() < effect.getDuration();
            }
        } else {
            return true;
        }
    }

    public static List<Vector> getHollowCube(Location corner1, Location corner2) {
        List<Vector> result = new ArrayList();
        int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
        int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
        int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
        int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
        int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
        int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

        int z;
        int y;
        for(z = minX; z <= maxX; ++z) {
            for(y = minZ; y <= maxZ; ++y) {
                result.add(new Vector(z, minY, y));
                result.add(new Vector(z, maxY, y));
            }
        }

        for(z = minX; z <= maxX; ++z) {
            for(y = minY; y <= maxY; ++y) {
                result.add(new Vector(z, y, minZ));
                result.add(new Vector(z, y, maxZ));
            }
        }

        for(z = minZ; z <= maxZ; ++z) {
            for(y = minY; y <= maxY; ++y) {
                result.add(new Vector(minX, y, z));
                result.add(new Vector(maxX, y, z));
            }
        }

        return result;
    }
}
