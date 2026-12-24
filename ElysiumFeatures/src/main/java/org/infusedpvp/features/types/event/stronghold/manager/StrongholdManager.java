package org.infusedpvp.features.types.event.stronghold.manager;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.sk89q.worldguard.bukkit.BukkitUtil;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;
import org.infusedpvp.features.types.event.stronghold.data.StrongholdBlock;
import org.infusedpvp.features.types.event.stronghold.data.StrongholdFile;

public class StrongholdManager {
    private final StrongholdFeature strongholdSystem;

    private final List<StrongholdBlock> toReplace;

    private final Set<Stronghold> registeredStrongholds;

    private final StrongholdFile file;

    public StrongholdFeature getStrongholdSystem() {
        return this.strongholdSystem;
    }

    public List<StrongholdBlock> getToReplace() {
        return this.toReplace;
    }

    public Set<Stronghold> getRegisteredStrongholds() {
        return this.registeredStrongholds;
    }

    public StrongholdFile getFile() {
        return this.file;
    }

    public StrongholdManager(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
        this.toReplace = new ArrayList<>();
        this.registeredStrongholds = new HashSet<>();
        this.file = new StrongholdFile();
    }

    public Stronghold getStronghold(Location location) {
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        if (worldGuard == null)
            return null;
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        if (regionManager == null)
            return null;
        List<String> regions = regionManager.getApplicableRegions(BukkitUtil.toVector(location)).getRegions().stream()
                .map(ProtectedRegion::getId)
                .collect(Collectors.toList());
        for (Stronghold stronghold : this.registeredStrongholds) {
            String regionId = stronghold.getInternal().toLowerCase() + "_cap";
            if (regions.contains(regionId))
                return stronghold;
        }
        return null;
    }

    public Stronghold getStrongholdWarZone(Location location) {
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));
        return this.registeredStrongholds.stream().filter(stronghold -> regions.contains(stronghold.getInternal().toLowerCase() + "_warzone")).findFirst().orElse(null);
    }

    public Stronghold getStrongholdBlocks(Location location) {
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        if (worldGuard == null) {
            Bukkit.getLogger().info("WorldGuard plugin not found");
            return null;
        }
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        if (regionManager == null) {
            Bukkit.getLogger().info("RegionManager not found for world: " + location.getWorld().getName());
            return null;
        }
        List<String> regions = regionManager.getApplicableRegions(BukkitUtil.toVector(location)).getRegions().stream()
                .map(ProtectedRegion::getId)
                .collect(Collectors.toList());
        for (Stronghold stronghold : this.registeredStrongholds) {
            String baseRegion = stronghold.getInternal().toLowerCase() + "_blocks";
            Pattern pattern = Pattern.compile("^" + Pattern.quote(baseRegion) + "(?:_\\d+)?$");
            for (String region : regions) {
                if (pattern.matcher(region).matches())
                    return stronghold;
            }
        }
        return null;
    }

    public void registerStronghold(Stronghold stronghold) {
        String controllerId = this.file.getString("strongholds." + stronghold.getInternal().toLowerCase() + ".controller", null);
        double percentage = this.file.getDouble("strongholds." + stronghold.getInternal().toLowerCase() + ".percentage", 0.0D);
        long timeCaptured = this.file.getLong("strongholds." + stronghold.getInternal().toLowerCase() + ".timeCaptured", 0L);
        int x = this.file.getInt("strongholds." + stronghold.getInternal().toLowerCase() + ".holox");
        int y = this.file.getInt("strongholds." + stronghold.getInternal().toLowerCase() + ".holoy");
        int z = this.file.getInt("strongholds." + stronghold.getInternal().toLowerCase() + ".holoz");
        if (controllerId != null)
            RunnableBuilder.bind(() -> {
                Faction controller = Factions.getInstance().getFactionById(controllerId);
                if (controller != null) {
                    stronghold.setController(controller, true);
                    stronghold.setPercentage(percentage);
                    stronghold.setTimeCaptured(timeCaptured);
                }
            }).runSyncLater(200L);
        this.registeredStrongholds.add(stronghold);
        stronghold.setHologramLoc(new Location(Bukkit.getWorld("world"), x, y, z));
    }

    public void saveStrongholds() {
        for (Stronghold stronghold : this.registeredStrongholds) {
            YamlConfiguration config = this.file.getConfig();
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".controller", (stronghold.getController() == null) ? null : stronghold.getController().getId());
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".percentage", stronghold.getPercentage());
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".timeCaptured", stronghold.getTimeCaptured());
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".holox", stronghold.getHologramLoc().getBlockX());
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".holoy", stronghold.getHologramLoc().getBlockY());
            config.set("strongholds." + stronghold.getInternal().toLowerCase() + ".holoz", stronghold.getHologramLoc().getBlockZ());
            this.file.save();
            stronghold.cleanup();
        }
    }

    public Stronghold getControllingStronghold(Player player) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (!fPlayer.hasFaction())
            return null;
        return getControllingStronghold(fPlayer.getFactionId());
    }

    public Stronghold getControllingStronghold(Faction faction) {
        return getControllingStronghold(faction.getId());
    }

    public Stronghold getControllingStronghold(String factionId) {
        return getRegisteredStrongholds().stream().filter(stronghold -> (stronghold.getController() != null && stronghold.getController().getId().equals(factionId))).findFirst().orElse(null);
    }

    public boolean isControlling(Player player, String strongholdName) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        return (fPlayer.hasFaction() && isControlling(fPlayer.getFactionId(), strongholdName));
    }

    public boolean isControlling(String factionId, String strongholdName) {
        Stronghold stronghold = getControllingStronghold(factionId);
        return (stronghold != null && stronghold.getInternal().equalsIgnoreCase(strongholdName));
    }

    public boolean hasHeldFor(String factionId, String strongholdName, long time, TimeUnit timeUnit) {
        Stronghold stronghold = getControllingStronghold(factionId);
        return (stronghold != null && stronghold.getInternal().equalsIgnoreCase(strongholdName) && stronghold.getTimeSinceCapture() >= timeUnit.toMillis(time));
    }

    public Stronghold findByName(String name) {
        return this.registeredStrongholds.stream().filter(stronghold -> stronghold.getInternal().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public boolean canControlStronghold(Faction faction) {
        Stronghold stronghold = getControllingStronghold(faction);
        return (stronghold == null);
    }
}


