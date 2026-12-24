package org.infusedpvp.features.types.deadmanchest.service;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WildAreaFinder {
    public static WildArea findWildArea(int widthChunks) {
        int boundX = 231;
        int boundZ = 231;
        String worldName = "world";
        Board board = Board.getInstance();
        int safety = 1000;
        while (--safety > 0) {
            int randX = ThreadLocalRandom.current().nextInt(-boundX, boundX + 1);
            int randZ = ThreadLocalRandom.current().nextInt(-boundZ, boundZ + 1);
            List<FLocation> fLocationList = getChunkLocations(randX, randZ, widthChunks, worldName);
            boolean allWilderness = true;
            for (FLocation fLocation : fLocationList) {
                if (!board.getFactionAt(fLocation).isWilderness()) {
                    allWilderness = false;
                    break;
                }
            }
            if (allWilderness) {
                double centerBlockX = ((randX << 4) + 7);
                double centerBlockZ = ((randZ << 4) + 7);
                return new WildArea(fLocationList, centerBlockX, centerBlockZ, worldName);
            }
        }
        return null;
    }

    private static List<FLocation> getChunkLocations(int centerX, int centerZ, int widthChunks, String worldName) {
        List<FLocation> chunkLocations = new ArrayList<>();
        widthChunks /= 2;
        for (int x = centerX - widthChunks; x <= centerX + widthChunks; x++) {
            for (int z = centerZ - widthChunks; z <= centerZ + widthChunks; z++)
                chunkLocations.add(new FLocation(worldName, x, z));
        }
        return chunkLocations;
    }
}


