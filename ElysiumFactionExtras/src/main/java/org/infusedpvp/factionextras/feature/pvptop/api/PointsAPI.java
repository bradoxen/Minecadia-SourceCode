package org.infusedpvp.factionextras.feature.pvptop.api;

import com.massivecraft.factions.Faction;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.manager.PointsManager;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;

public class PointsAPI {

    private static final PointsManager pointsManager = FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager();

    public static void addPoints(Faction faction, PointsSource source, int amount) {
        pointsManager.addPoints(faction, source, amount);
    }

    public static int getPoints(Faction faction, PointsSource source) {
        return pointsManager.getPoints(faction, source);
    }

    public static int getTotalPoints(Faction faction) {
        return pointsManager.getTotalPoints(faction);
    }
}