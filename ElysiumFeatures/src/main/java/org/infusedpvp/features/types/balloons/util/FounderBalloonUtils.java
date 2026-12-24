package org.infusedpvp.features.types.balloons.util;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.data.config.FounderBalloonConfig;

public class FounderBalloonUtils {
    public static void storeBalloon(Player player, Balloon balloon) {
        FounderBalloonConfig config = FeatureManager.getInstance().getByClass(BalloonFeature.class).getConfig();
        String playerUUIDString = player.getUniqueId().toString();
        List<String> strings = config.config.getStringList(playerUUIDString);
        strings.add(balloon.getName());
        config.reload();
        config.config.set(playerUUIDString, strings);
        config.save();
    }

    public static void removeBalloon(Player player, Balloon balloon) {
        FounderBalloonConfig config = FeatureManager.getInstance().getByClass(BalloonFeature.class).getConfig();
        List<String> strings = config.config.getStringList(player.getUniqueId().toString());
        strings.remove(balloon.getName());
        config.reload();
        config.config.set(player.getUniqueId().toString(), strings);
        config.save();
    }

    public static boolean hasBalloon(Player player, Balloon balloon) {
        FounderBalloonConfig config = FeatureManager.getInstance().getByClass(BalloonFeature.class).getConfig();
        return config.getStringList(player.getUniqueId().toString()).contains(balloon.getName());
    }

    public static List<Balloon> getAllBalloons(Player player) {
        FounderBalloonConfig config = FeatureManager.getInstance().getByClass(BalloonFeature.class).getConfig();
        List<Balloon> balloons = new ArrayList<>();
        for (String s : config.getStringList(player.getUniqueId().toString())) {
            Balloon balloon = FeatureManager.getInstance().getByClass(BalloonFeature.class).getManager().getByName(s);
            if (balloon != null)
                balloons.add(balloon);
        }
        return balloons;
    }
}


