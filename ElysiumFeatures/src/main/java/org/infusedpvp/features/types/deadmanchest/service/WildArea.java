package org.infusedpvp.features.types.deadmanchest.service;

import com.massivecraft.factions.FLocation;

import java.util.List;

public class WildArea {
    public List<FLocation> chunks;

    public double centerX;

    public double centerZ;

    public String worldName;

    public WildArea(List<FLocation> chunks, double centerX, double centerZ, String worldName) {
        this.chunks = chunks;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.worldName = worldName;
    }
}


 