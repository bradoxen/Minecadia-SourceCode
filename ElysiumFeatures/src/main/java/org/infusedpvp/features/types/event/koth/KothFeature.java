package org.infusedpvp.features.types.event.koth;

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
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.EventsCommand;
import org.infusedpvp.features.types.event.koth.data.Koth;
import org.infusedpvp.features.types.event.koth.data.KothFile;
import org.infusedpvp.features.types.event.koth.warp.WarpKoth;
import org.infusedpvp.features.types.event.koth.warp.WarpKothListener;
import org.infusedpvp.features.types.event.koth.warp.WarpKothTask;
import org.infusedpvp.features.types.event.koth.warp.scoreboard.KothScoreboard;
import org.infusedpvp.modules.ModulesPlugin;

public class KothFeature extends Feature {
    private final Map<String, Koth> koths = new HashMap<>();

    private List<Location> spawnLocations;

    private KothFile kothFile;

    private Koth koth;

    private long nextKoth;

    public Map<String, Koth> getKoths() {
        return this.koths;
    }

    public List<Location> getSpawnLocations() {
        return this.spawnLocations;
    }

    public void setKothFile(KothFile kothFile) {
        this.kothFile = kothFile;
    }

    public KothFile getKothFile() {
        return this.kothFile;
    }

    public void setKoth(Koth koth) {
        this.koth = koth;
    }

    public Koth getKoth() {
        return this.koth;
    }

    public void setNextKoth(long nextKoth) {
        this.nextKoth = nextKoth;
    }

    public long getNextKoth() {
        return this.nextKoth;
    }

    public KothFeature() {
        super("Koth", "&5&lKOTH &8➼ &7");
    }

    public void onEnable() {
        this.spawnLocations = new ArrayList<>();
        loadSpawnLocations();
        this.kothFile = new KothFile();

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Koth.class, c -> {
            String arg = c.popFirstArg();
            Koth koth = this.koths.get(arg.toLowerCase());
            if (koth != null)
                return koth;
            throw new InvalidCommandArgument(prefix("&cThe koth '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("koths", c -> this.koths.values().stream().map(Koth::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new KothCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new EventsCommand());
        registerListener(new KothListener(this));

        RunnableBuilder.bind(() -> {
            if (BukkitUtil.getOnlinePlayers().size() < 5)
                return;
            if (this.koth == null && this.nextKoth <= System.currentTimeMillis()) {
                Koth newKoth = getRandomKoth();
                this.koth = new Koth(newKoth.getName(), newKoth.getColor()).setHologramLocation(newKoth.getHologramLocation());
                this.koth.start();
            }
        }).runAsyncTimer(400L, 20L);

        RunnableBuilder.bind(new KothTask(this)).runAsyncTimer(300L, 10L);
        RunnableBuilder.bind(new WarpKothTask(this)).runAsyncTimer(300L, 1200L);

        this.nextKoth = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30L);
        loadKoths();

        WarpKoth warpKoth = new WarpKoth();
        this.koths.put(warpKoth.getName().toLowerCase(), warpKoth);

        registerListener(new WarpKothListener(warpKoth, this));
        ModulesPlugin.getInstance().getScoreboardManager().addBoard(new KothScoreboard(ModulesPlugin.getInstance().getScoreboardManager()));
    }

    public void onDisable() {
        if (this.koth != null)
            this.koth.end();

        saveKoths();
    }

    public Koth getByName(String name) {
        return this.koths.get(name.toLowerCase());
    }

    private void loadKoths() {
        ConfigurationSection section = this.kothFile.getConfig().getConfigurationSection("koths");
        if (section != null)
            for (String key : section.getKeys(false)) {
                String name = section.getString(key + ".name");
                ChatColor color = ChatColor.valueOf(section.getString(key + ".color"));
                boolean enabled = section.getBoolean(key + ".enabled");
                String locString = section.getString(key + ".hologram", null);
                Location hologramLocation = (locString == null) ? null : LocUtil.deserializeLocation(locString);
                this.koths.put(name.toLowerCase(), new Koth(name, color).setEnabled(enabled).setHologramLocation(hologramLocation));
            }
    }

    public void loadSpawnLocations() {
        this.spawnLocations.add(new Location(Bukkit.getWorld("warp_koth"), -223.0D, 70.0D, 170.0D));
        this.spawnLocations.add(new Location(Bukkit.getWorld("warp_koth"), -209.0D, 70.0D, -181.0D));
        this.spawnLocations.add(new Location(Bukkit.getWorld("warp_koth"), 12.0D, 70.0D, -281.0D));
        this.spawnLocations.add(new Location(Bukkit.getWorld("warp_koth"), 282.0D, 70.0D, -62.0D));
        this.spawnLocations.add(new Location(Bukkit.getWorld("warp_koth"), 124.0D, 70.0D, 218.0D));
    }

    private void saveKoths() {
        for (Koth koth : this.koths.values()) {
            YamlConfiguration config = this.kothFile.getConfig();

            config.set("koths." + koth.getName().toLowerCase() + ".name", koth.getName());
            config.set("koths." + koth.getName().toLowerCase() + ".enabled", koth.isEnabled());
            config.set("koths." + koth.getName().toLowerCase() + ".color", koth.getColor().name());

            if (koth.getHologramLocation() != null)
                config.set("koths." + koth.getName().toLowerCase() + ".hologram", LocUtil.serializeLocation(koth.getHologramLocation()));

            this.kothFile.save();
        }
    }

    public Koth getRandomKoth() {
        ArrayList<Koth> koths = new ArrayList<>(this.koths.values());
        koths.remove(this.koths.get("warp"));

        Koth koth = koths.get(RandomUtil.getRandInt(0, koths.size() - 1));
        return koth.isEnabled() ? koth : getRandomKoth();
    }

    public Koth getKoth(Location location) {
        if (this.koth == null)
            return null;

        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());

        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));
        if (regions.contains(this.koth.getName().toLowerCase() + "_koth"))
            return this.koth;

        return null;
    }

    public Location getRandomLocation() {
        if (this.spawnLocations.isEmpty())
            return null;

        int index = RandomUtil.getRandInt(0, this.spawnLocations.size() - 1);
        return this.spawnLocations.get(index);
    }
}


