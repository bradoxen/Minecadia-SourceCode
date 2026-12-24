package org.infusedpvp.features.types.event.citadel;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import com.sk89q.worldguard.bukkit.BukkitUtil;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.citadel.data.Citadel;
import org.infusedpvp.features.types.event.citadel.data.CitadelFile;

public class CitadelFeature extends Feature {
    private final Map<String, Citadel> citadels = new HashMap<>();

    private List<Location> spawnLocations;

    private CitadelFile citadelFile;

    private Citadel citadel;

    private long nextKoth;

    public Map<String, Citadel> getCitadels() {
        return this.citadels;
    }

    public List<Location> getSpawnLocations() {
        return this.spawnLocations;
    }

    public void setCitadelFile(CitadelFile citadelFile) {
        this.citadelFile = citadelFile;
    }

    public CitadelFile getCitadelFile() {
        return this.citadelFile;
    }

    public void setCitadel(Citadel citadel) {
        this.citadel = citadel;
    }

    public Citadel getCitadel() {
        return this.citadel;
    }

    public void setNextKoth(long nextKoth) {
        this.nextKoth = nextKoth;
    }

    public long getNextKoth() {
        return this.nextKoth;
    }

    public CitadelFeature() {
        super("Citadel", "&c&lCitadel &8➼ &7");
    }

    public void onEnable() {
        this.spawnLocations = new ArrayList<>();
        this.citadelFile = new CitadelFile();
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Citadel.class, c -> {
            String arg = c.popFirstArg();
            Citadel citadel = this.citadels.get(arg.toLowerCase());
            if (citadel != null)
                return citadel;
            throw new InvalidCommandArgument(prefix("&cThe citadel '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("citadels", c -> this.citadels.values().stream().map(Citadel::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new CitadelCommand(this));
        registerListener(new CitadelListener(this));
        RunnableBuilder.bind(new CitadelTask(this)).runAsyncTimer(300L, 10L);
        RunnableBuilder.bind(new CitadelStartTask(this, this.citadelFile)).runAsyncTimer(0L, 20L);
        loadCitadels();
    }

    public void onDisable() {
        if (this.citadel != null)
            this.citadel.end();
        saveCitadels();
    }

    public Citadel getByName(String name) {
        return this.citadels.get(name.toLowerCase());
    }

    private void loadCitadels() {
        ConfigurationSection section = this.citadelFile.getConfig().getConfigurationSection("citadels");
        if (section != null)
            for (String key : section.getKeys(false)) {
                String name = section.getString(key + ".name");
                ChatColor color = ChatColor.valueOf(section.getString(key + ".color"));
                boolean enabled = section.getBoolean(key + ".enabled");
                String locString = section.getString(key + ".hologram", null);
                Location hologramLocation = (locString == null) ? null : LocUtil.deserializeLocation(locString);
                this.citadels.put(name.toLowerCase(), new Citadel(name, color).setEnabled(enabled).setHologramLocation(hologramLocation));
            }
    }

    private void saveCitadels() {
        for (Citadel citadel : this.citadels.values()) {
            YamlConfiguration config = this.citadelFile.getConfig();
            config.set("citadels." + citadel.getName().toLowerCase() + ".name", citadel.getName());
            config.set("citadels." + citadel.getName().toLowerCase() + ".enabled", citadel.isEnabled());
            config.set("citadels." + citadel.getName().toLowerCase() + ".color", citadel.getColor().name());
            if (citadel.getHologramLocation() != null)
                config.set("citadels." + citadel.getName().toLowerCase() + ".hologram", LocUtil.serializeLocation(citadel.getHologramLocation()));
            this.citadelFile.save();
        }
    }

    public Citadel getCitadel(Location location) {
        if (this.citadel == null)
            return null;
        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));
        if (regions.contains(this.citadel.getName().toLowerCase() + "_citadel"))
            return this.citadel;
        return null;
    }
}


