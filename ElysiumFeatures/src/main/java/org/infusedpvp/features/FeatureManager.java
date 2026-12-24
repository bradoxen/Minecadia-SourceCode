package org.infusedpvp.features;

import java.util.HashMap;

import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.features.events.FeatureDisableEvent;
import org.infusedpvp.features.events.FeatureEnableEvent;

public class FeatureManager {
    public HashMap<String, Feature> getByName() {
        return this.byName;
    }

    public HashMap<Class<? extends Feature>, Feature> getByClass() {
        return this.byClass;
    }

    private final HashMap<String, Feature> byName = new HashMap<>();

    private final HashMap<Class<? extends Feature>, Feature> byClass = new HashMap<>();

    public static FeatureManager getInstance() {
        return FeaturesPlugin.getPlugin(FeaturesPlugin.class).getFeatureManager();
    }

    public Feature getByName(String name) {
        return this.byName.get(name);
    }

    public <T extends Feature> T getByClass(Class<T> clazz) {
        return clazz.cast(this.byClass.get(clazz));
    }

    public void addFeature(Feature feature) {
        this.byName.put(feature.getInternalName(), feature);
        this.byClass.put(feature.getClass(), feature);
    }

    public void loadFeatures() {
        for (Feature feature : this.byName.values()) {
            if (feature.isEnabled())
                continue;
            try {
                Logger.log("Enabling Feature (" + feature.getInternalName() + ")");
                feature.onEnable();
                feature.setEnabled(true);
                FeatureEnableEvent enableEvent = new FeatureEnableEvent(feature);
                enableEvent.call();
            } catch (Exception ex) {
                Logger.log("There was an error enabling Feature " + feature.getInternalName() + ": ");
                ex.printStackTrace();
            }
        }
    }

    public void loadFeature(Feature feature) {
        if (!feature.isEnabled())
            try {
                this.byName.put(feature.getInternalName(), feature);
                this.byClass.put(feature.getClass(), feature);
                Logger.log("Enabling Feature (" + feature.getInternalName() + ")");
                feature.onEnable();
                feature.setEnabled(true);
                FeatureEnableEvent enableEvent = new FeatureEnableEvent(feature);
                enableEvent.call();
            } catch (Exception ex) {
                Logger.log("There was an error enabling Feature " + feature.getInternalName() + ": ");
                ex.printStackTrace();
            }
    }

    public void unloadFeatures() {
        for (Feature feature : this.byName.values()) {
            if (!feature.isEnabled())
                continue;
            try {
                Logger.log("Disabling Feature (" + feature.getInternalName() + ")");
                feature.onDisable();
                feature.setEnabled(false);
                FeatureDisableEvent disableEvent = new FeatureDisableEvent(feature);
                disableEvent.call();
            } catch (Exception ex) {
                Logger.log("There was an error enabling Feature " + feature.getInternalName() + ": ");
                ex.printStackTrace();
            }
        }
    }
}


