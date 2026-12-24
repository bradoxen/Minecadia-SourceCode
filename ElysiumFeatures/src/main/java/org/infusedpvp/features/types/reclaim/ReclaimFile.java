package org.infusedpvp.features.types.reclaim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.features.FeaturesPlugin;

public class ReclaimFile extends Configuration {
    private Map<String, List<String>> groups;

    private List<String> reclaimed;

    public void setGroups(Map<String, List<String>> groups) {
        this.groups = groups;
    }

    public void setReclaimed(List<String> reclaimed) {
        this.reclaimed = reclaimed;
    }

    public Map<String, List<String>> getGroups() {
        return this.groups;
    }

    public List<String> getReclaimed() {
        return this.reclaimed;
    }

    public ReclaimFile() {
        super("reclaim", FeaturesPlugin.getInstance());
        this.groups = new HashMap<>();
        this.reclaimed = new ArrayList<>();
    }

    public void loadGroups() {
        this.groups.clear();
        if (this.config.contains("reclaim")) {
            for (String key : this.config.getConfigurationSection("reclaim").getKeys(false))
                this.groups.put(key, this.config.getStringList("reclaim." + key + ".commands"));
        } else {
            this.config.createSection("reclaim");
            save();
        }
    }

    public void loadReclaimed() {
        this.reclaimed.clear();
        if (this.config.contains("reclaimed")) {
            this.reclaimed = this.config.getStringList("reclaimed");
        } else {
            this.config.createSection("reclaimed");
            save();
        }
    }

    public void saveReclaimed() {
        reload();
        this.config.set("reclaimed", this.reclaimed);
        save();
        reload();
    }
}


