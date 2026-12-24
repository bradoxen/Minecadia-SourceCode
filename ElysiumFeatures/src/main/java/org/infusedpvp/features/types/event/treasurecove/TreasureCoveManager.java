package org.infusedpvp.features.types.event.treasurecove;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.treasurecove.data.ChestStatus;
import org.infusedpvp.features.types.event.treasurecove.data.TreasureChest;
import org.infusedpvp.features.types.event.treasurecove.data.TreasureCoveFile;

public class TreasureCoveManager {
    public List<TreasureChest> treasureChests;

    private long nextTreasureCove;

    public void setTreasureChests(List<TreasureChest> treasureChests) {
        this.treasureChests = treasureChests;
    }

    public void setNextTreasureCove(long nextTreasureCove) {
        this.nextTreasureCove = nextTreasureCove;
    }

    public void setTreasureCoveFile(TreasureCoveFile treasureCoveFile) {
        this.treasureCoveFile = treasureCoveFile;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public List<TreasureChest> getTreasureChests() {
        return this.treasureChests;
    }

    public long getNextTreasureCove() {
        return this.nextTreasureCove;
    }

    private static final long COVE_INTERVAL = TimeUnit.HOURS.toMillis(2L);

    private TreasureCoveFile treasureCoveFile;

    private final TreasureCoveFeature treasureCoveFeature;

    public TreasureCoveFile getTreasureCoveFile() {
        return this.treasureCoveFile;
    }

    public TreasureCoveFeature getTreasureCoveFeature() {
        return this.treasureCoveFeature;
    }

    public boolean running = false;

    public boolean isRunning() {
        return this.running;
    }

    public TreasureCoveManager(TreasureCoveFeature treasureCoveFeature) {
        this.treasureCoveFeature = treasureCoveFeature;
        this.treasureChests = new ArrayList<>();
        this.treasureCoveFile = new TreasureCoveFile();
        loadChests();
        scheduleTreasureCove();
    }

    public void loadChests() {
        this.treasureChests.clear();
        List<String> serializedLocations = this.treasureCoveFile.getStringList("chests.locations");
        for (String serializedLocation : serializedLocations) {
            Location location = LocUtil.deserializeLocation(serializedLocation);
            TreasureChest chest = new TreasureChest(location);
            this.treasureChests.add(chest);
            location.getBlock().setMetadata("treasureChest", new FixedMetadataValue(FeaturesPlugin.getInstance(), chest.getUuid()));
        }
    }

    public boolean isChest(Block block) {
        return block.hasMetadata("treasureChest");
    }

    public TreasureChest getChestByLocation(Location location) {
        return this.treasureChests.stream().filter(treasureChest -> location.equals(treasureChest.getLocation())).findAny().orElse(null);
    }

    public TreasureChest getChestByUUID(UUID uuid) {
        return this.treasureChests.stream().filter(treasureChest -> treasureChest.getUuid().equals(uuid)).findAny().orElse(null);
    }

    public List<TreasureChest> getClaimedChests() {
        return this.treasureChests.stream().filter(TreasureChest::isClaimed).collect(Collectors.toList());
    }

    public void unclaimAllChests() {
        for (TreasureChest chest : this.treasureChests) {
            chest.setClaimed(false);
            chest.setChestStatus(ChestStatus.UNCLAIMED);
            chest.getSecondLine().setText(StringUtil.color("&d&l • &fStatus: " + chest.getChestStatus().getDisplayName()));
        }
    }

    public void scheduleTreasureCove() {
        this.nextTreasureCove = System.currentTimeMillis() + COVE_INTERVAL;
    }

    public void startTreasureCove() {
        this.running = true;
        Bukkit.broadcastMessage(this.treasureCoveFeature.prefix("All Chests have been &drestocked&7, loot them before its too late&7!"));
        unclaimAllChests();
    }

    public void endTreasureCove() {
        this.running = false;
        Bukkit.broadcastMessage(this.treasureCoveFeature.prefix("All Chests have been &dlooted&7, they will restock in &f2 hours&7!"));
        scheduleTreasureCove();
        for (TreasureChest treasureChest : this.treasureChests) {
            treasureChest.setChestStatus(ChestStatus.INACTIVE);
            treasureChest.getSecondLine().setText(StringUtil.color("&d&l • &fStatus: " + treasureChest.getChestStatus().getDisplayName()));
        }
    }

    public String getTimeUntilTreasureCoveFormatted() {
        long currentTime = System.currentTimeMillis();
        long timeRemainingMillis = this.nextTreasureCove - currentTime;
        if (timeRemainingMillis < 0L)
            return "0 seconds";
        long hours = TimeUnit.MILLISECONDS.toHours(timeRemainingMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeRemainingMillis) % 60L;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeRemainingMillis) % 60L;
        StringBuilder formattedTime = new StringBuilder();
        if (hours > 0L) {
            formattedTime.append(hours).append(" hour");
            if (hours > 1L)
                formattedTime.append("s");
            formattedTime.append(" ");
        }
        if (minutes > 0L) {
            formattedTime.append(minutes).append(" minute");
            if (minutes > 1L)
                formattedTime.append("s");
            formattedTime.append(" ");
        }
        if (seconds > 0L || (hours == 0L && minutes == 0L)) {
            if (formattedTime.length() > 0)
                formattedTime.append("and ");
            formattedTime.append(seconds).append(" second");
            if (seconds > 1L)
                formattedTime.append("s");
        }
        return formattedTime.toString().trim();
    }

    public long getTimeTillTreasureCove() {
        if (isRunning())
            return 0L;
        return this.nextTreasureCove - System.currentTimeMillis();
    }
}


 