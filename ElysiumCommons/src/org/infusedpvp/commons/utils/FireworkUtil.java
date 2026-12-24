package org.infusedpvp.commons.utils;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class FireworkUtil {
    private static final List<Color> COLORS;

    public FireworkUtil() {
    }

    public static Entity randomFirework(Location location) {
        Firework firework = (Firework)location.getWorld().spawn(location, Firework.class);
        FireworkMeta fireworkMeta = firework.getFireworkMeta();
        fireworkMeta.addEffects(new FireworkEffect[]{FireworkEffect.builder().with(Type.BALL_LARGE).withColor(COLORS).trail(false).flicker(false).build()});
        fireworkMeta.setPower(0);
        firework.setFireworkMeta(fireworkMeta);
        firework.getClass();
        RunnableBuilder.bind(firework::detonate).runSyncLater(2L);
        return firework;
    }

    static {
        COLORS = Arrays.asList(Color.AQUA, Color.BLACK, Color.BLUE, Color.FUCHSIA, Color.GRAY, Color.GREEN, Color.LIME, Color.MAROON, Color.ORANGE, Color.NAVY, Color.OLIVE, Color.PURPLE, Color.RED, Color.SILVER, Color.WHITE, Color.YELLOW);
    }
}
