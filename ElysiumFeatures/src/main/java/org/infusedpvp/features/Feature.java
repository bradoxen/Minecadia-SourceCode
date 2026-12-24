package org.infusedpvp.features;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.StringUtil;

public abstract class Feature {
    private String internalName;

    private String prefix;

    private boolean loaded;

    private boolean enabled;

    private Set<Listener> listeners;

    private FeaturesPlugin main;

    public void setInternalName(String internalName) {
        this.internalName = internalName;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setListeners(Set<Listener> listeners) {
        this.listeners = listeners;
    }

    public void setMain(FeaturesPlugin main) {
        this.main = main;
    }

    public String getInternalName() {
        return this.internalName;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Set<Listener> getListeners() {
        return this.listeners;
    }

    public FeaturesPlugin getMain() {
        return this.main;
    }

    protected Feature(String internalName, String prefix) {
        this.internalName = internalName;
        this.prefix = StringUtil.color(prefix);
        this.listeners = new HashSet<>();
        this.main = FeaturesPlugin.getPlugin(FeaturesPlugin.class);
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public <T extends Listener> void registerListener(T t) {
        if (this.listeners.add(t))
            FeaturesPlugin.getInstance().getServer().getPluginManager().registerEvents(t, getMain());
    }

    public <T extends Listener> void unregisterListener(T t) {
        if (this.listeners.remove(t))
            HandlerList.unregisterAll(t);
    }

    public void unregisterListeners() {
        this.listeners.forEach(HandlerList::unregisterAll);
        this.listeners.clear();
    }

    public String prefix(String string, Object... arguments) {
        return getPrefix() + StringUtil.colorFormat(string, arguments);
    }
}


