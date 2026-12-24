package org.infusedpvp.factionextras.feature.ftop.util;

import com.google.common.collect.Maps;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.manager.FTopManager;
import org.infusedpvp.factionextras.feature.ftop.struct.ValuedLocation;
import org.infusedpvp.features.FeatureManager;

import java.util.*;
import java.util.stream.Collectors;


public class FTopUtil {

    public static int getFactionPlacement(String factionName) {
        FTopManager manager = FeatureManager.getInstance().getByClass(FTopFeature.class).getManager();
        Map<String, Long> factionValues = new HashMap<>();

        for (Map.Entry<String, Map<Location, ValuedLocation>> entry : manager.getTopFactionsMap().entrySet()) {
            long totalValue = 0;
            for (ValuedLocation valuedLocation : entry.getValue().values()) {
                totalValue += valuedLocation.getTotalValue();
            }
            factionValues.put(entry.getKey(), totalValue);
        }

        List<Map.Entry<String, Long>> sortedFactionList = factionValues.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toList());

        for (int i = 0; i < sortedFactionList.size(); i++) {
            Map.Entry<String, Long> entry = sortedFactionList.get(i);
            if (entry.getKey().equalsIgnoreCase(factionName)) {
                return i + 1;
            }
        }

        return -1;
    }

    public static Map<String, Map<Location, ValuedLocation>> organizeFactionMap(Map<String, Map<Location, ValuedLocation>> factionMap) {
        return factionMap.entrySet().stream().sorted(Map.Entry.<String, Map<Location, ValuedLocation>>comparingByValue(Comparator.comparingLong(FTopUtil::getTotalValue)).reversed()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue, LinkedHashMap::new));
    }

    private static long getTotalValue(Map<Location, ValuedLocation> valuedLocations) {
        return valuedLocations.values()
                .stream()
                .mapToLong(ValuedLocation::getTotalValue)
                .sum();
    }

    public static Map<EntityType, Integer> getCounts(Map<Location, ValuedLocation> map) {
        Map<EntityType, Integer> counts = Maps.newHashMap();

        for (ValuedLocation location : map.values()) {
            counts.merge(location.getEntityType(), location.getAmount(), Integer::sum);
        }

        return counts;
    }
}