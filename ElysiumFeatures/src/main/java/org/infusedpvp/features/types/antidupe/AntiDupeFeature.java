package org.infusedpvp.features.types.antidupe;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.antidupe.data.AntiDupeFile;

public class AntiDupeFeature extends Feature implements Listener {
    private final Map<UUID, Long> uuid = new HashMap<>();

    private AntiDupeFile antiDupeFile;

    public Map<UUID, Long> getUuid() {
        return this.uuid;
    }

    public AntiDupeFile getAntiDupeFile() {
        return this.antiDupeFile;
    }

    public AntiDupeFeature() {
        super("AntiDupe", "&b&lAnti Dupe &8➼ &7");
    }

    public void onEnable() {
        this.antiDupeFile = new AntiDupeFile();
        loadData();
        Logger.log("Loaded " + this.uuid.size() + " uuids");
        Bukkit.getServer().getPluginManager().registerEvents(new AntiDupeListener(), FeaturesPlugin.getInstance());
    }

    public void loadData() {
        if (this.antiDupeFile.getConfig().contains("duped_uuids"))
            for (String key : this.antiDupeFile.getConfig().getConfigurationSection("duped_uuids").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                long timestamp = this.antiDupeFile.getLong("duped_uuids." + key);
                this.uuid.put(uuid, timestamp);
            }
    }

    public void saveData() {
        for (Map.Entry<UUID, Long> entry : this.uuid.entrySet())
            this.antiDupeFile.getConfig().set("duped_uuids." + entry.getKey().toString(), entry.getValue());

        this.antiDupeFile.save();
    }

    public void addUUID(UUID uuid, long timestamp) {
        this.uuid.put(uuid, timestamp);
    }

    public boolean isDuplicate(UUID uuid) {
        return this.uuid.containsKey(uuid);
    }

    public void onDisable() {
        saveData();
    }
}


