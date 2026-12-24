package org.infusedpvp.factionextras.feature.pvptop.struct;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class FactionPoints {

    private final EnumMap<PointsSource, Integer> pointsMap;

    public FactionPoints() {
        this.pointsMap = new EnumMap<>(PointsSource.class);
        for (PointsSource source : PointsSource.values()) {
            pointsMap.put(source, 0);
        }
    }

    public void addPoints(PointsSource source, int amount) {
        pointsMap.put(source, pointsMap.getOrDefault(source, 0) + amount);
    }

    public int getPoints(PointsSource source) {
        return pointsMap.getOrDefault(source, 0);
    }

    public int getTotalPoints() {
        return pointsMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<String, Integer> toMap() {
        Map<String, Integer> map = new HashMap<>();
        for (Map.Entry<PointsSource, Integer> entry : pointsMap.entrySet()) {
            map.put(entry.getKey().name(), entry.getValue());
        }
        return map;
    }

    public static FactionPoints fromMap(Map<String, Integer> map) {
        FactionPoints factionPoints = new FactionPoints();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            factionPoints.pointsMap.put(PointsSource.valueOf(entry.getKey()), entry.getValue());
        }
        return factionPoints;
    }
}