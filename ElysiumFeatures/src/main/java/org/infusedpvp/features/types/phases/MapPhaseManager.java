package org.infusedpvp.features.types.phases;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.phases.data.MapPhaseFile;
import org.infusedpvp.features.types.phases.data.Phase;

public class MapPhaseManager {
    private Map<String, Phase> phases;

    private Phase currentPhase;

    public final MapPhasesFeature mapPhasesFeature;

    private final MapPhaseFile mapPhaseFile;

    private final Map<Phase, Long> lastPhaseEndWarning;

    private final Map<Phase, Long> lastPhaseStartWarning;

    public Map<String, Phase> getPhases() {
        return this.phases;
    }

    public MapPhasesFeature getMapPhasesFeature() {
        return this.mapPhasesFeature;
    }

    public MapPhaseFile getMapPhaseFile() {
        return this.mapPhaseFile;
    }

    public Map<Phase, Long> getLastPhaseEndWarning() {
        return this.lastPhaseEndWarning;
    }

    public Map<Phase, Long> getLastPhaseStartWarning() {
        return this.lastPhaseStartWarning;
    }

    private final long PHASE_WARNING_INTERVAL_MINUTES = 5L;

    public long getPHASE_WARNING_INTERVAL_MINUTES() {
        getClass();
        return 5L;
    }

    private final long PHASE_WARNING_INTERVAL_SECONDS = 30L;

    public long getPHASE_WARNING_INTERVAL_SECONDS() {
        getClass();
        return 30L;
    }

    private final long PHASE_CRITICAL_WARNING_SECONDS = 5L;

    private static final long FIVE_MINUTES_MS = 300000L;

    private static final long ONE_MINUTE_MS = 60000L;

    private static final long THIRTY_SECONDS_MS = 30000L;

    private static final long TEN_SECONDS_MS = 10000L;

    private static final long FIVE_SECONDS_MS = 5000L;

    public long getPHASE_CRITICAL_WARNING_SECONDS() {
        getClass();
        return 5L;
    }

    public MapPhaseManager(MapPhasesFeature mapPhasesFeature) {
        this.mapPhasesFeature = mapPhasesFeature;
        this.phases = new HashMap<>();
        this.mapPhaseFile = new MapPhaseFile();
        this.lastPhaseEndWarning = new HashMap<>();
        this.lastPhaseStartWarning = new HashMap<>();
        loadPhasesFromConfig();
        RunnableBuilder.bind(() -> {
            try {
                LocalDateTime now = LocalDateTime.now();
                boolean phaseFound = false;
                for (Phase phase : this.phases.values()) {
                    if (phase == null)
                        continue;
                    if (phase.isActive(now)) {
                        if (this.currentPhase == null || !this.currentPhase.equals(phase)) {
                            this.currentPhase = phase;
                            Bukkit.broadcastMessage(mapPhasesFeature.prefix("The {0} &7Phase has just begun!", this.currentPhase.getDisplayName()));
                            Bukkit.getOnlinePlayers().forEach(player -> player.sendTitle(new Title(
                                    StringUtil.color("&3&lMap Phase"),
                                    StringUtil.color("&fThe " + phase.getDisplayName() + " &fhas just &abegun&f!"), 10, 60, 10)));
                        }
                        checkPhaseEndWarning(now, phase);
                        phaseFound = true;
                        break;
                    }
                }
                if (this.currentPhase != null && !phaseFound &&
                        this.currentPhase.hasEnded(now)) {
                    Bukkit.broadcastMessage(mapPhasesFeature.prefix("The {0} &7Phase has just ended!", this.currentPhase.getDisplayName()));
                    this.currentPhase = null;
                }
                if (!phaseFound)
                    checkUpcomingPhaseWarnings(now);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).runAsyncTimer(0L, 20L);
    }

    private void checkPhaseEndWarning(LocalDateTime now, Phase phase) {
        if (phase == null)
            return;
        Duration remainingDuration = Duration.between(now, phase.getEndTime());
        long remainingMillis = remainingDuration.toMillis();
        long minutesRemaining = remainingDuration.toMinutes();
        long secondsRemaining = remainingDuration.getSeconds();
        long lastWarningTime = this.lastPhaseEndWarning.getOrDefault(phase, 0L);
        long currentTimeMillis = System.currentTimeMillis();
        if (minutesRemaining > 30L && remainingMillis % 300000L < 1000L) {
            if (currentTimeMillis - lastWarningTime >= 300000L) {
                broadcastPhaseEndWarning(phase, minutesRemaining, "minutes");
                this.lastPhaseEndWarning.put(phase, currentTimeMillis);
            }
        } else if (remainingMillis <= 60000L && remainingMillis > 30000L) {
            if (secondsRemaining % 30L == 0L && currentTimeMillis - lastWarningTime >= 1000L) {
                broadcastPhaseEndWarning(phase, secondsRemaining, "seconds");
                this.lastPhaseEndWarning.put(phase, currentTimeMillis);
            }
        } else if (remainingMillis <= 30000L && remainingMillis > 10000L) {
            if (secondsRemaining % 10L == 0L && currentTimeMillis - lastWarningTime >= 1000L) {
                broadcastPhaseEndWarning(phase, secondsRemaining, "seconds");
                this.lastPhaseEndWarning.put(phase, currentTimeMillis);
            }
        } else if (remainingMillis <= 5000L &&
                secondsRemaining > 0L && currentTimeMillis - lastWarningTime >= 1000L) {
            if (secondsRemaining <= 5L && secondsRemaining > 0L)
                broadcastPhaseEndWarning(phase, secondsRemaining, "seconds");
            this.lastPhaseEndWarning.put(phase, currentTimeMillis);
        }
    }

    private void broadcastPhaseEndWarning(Phase phase, long timeRemaining, String timeUnit) {
        if (timeRemaining <= 0L)
            return;
        Bukkit.broadcastMessage(this.mapPhasesFeature.prefix("The {0} &7Phase will end in {1} {2}!", phase.getDisplayName(), timeRemaining, timeUnit));
        Bukkit.getOnlinePlayers().forEach(player -> player.sendTitle(new Title(
                StringUtil.color("&3&lMap Phase"),
                StringUtil.color("&fThe " + phase.getDisplayName() + " &fis &cending&f in " + timeRemaining + " " + timeUnit + "!"), 10, 60, 10)));
    }

    private void checkUpcomingPhaseWarnings(LocalDateTime now) {
        for (Phase phase : this.phases.values()) {
            if (phase == null)
                continue;
            LocalDateTime startTime = phase.getStartTime();
            if (startTime == null) {
                System.out.println("Warning: Phase start time is null for phase: " + phase.getDisplayName());
                continue;
            }
            if (!phase.isActive(now) && startTime.isAfter(now)) {
                Duration timeUntilStart = Duration.between(now, startTime);
                long timeMillisUntilStart = timeUntilStart.toMillis();
                long minutesUntilStart = timeUntilStart.toMinutes();
                long secondsUntilStart = timeUntilStart.getSeconds();
                long lastWarningTime = this.lastPhaseStartWarning.getOrDefault(phase, 0L);
                long currentTimeMillis = System.currentTimeMillis();
                if (minutesUntilStart > 30L && timeMillisUntilStart % 300000L < 1000L) {
                    if (currentTimeMillis - lastWarningTime >= 300000L) {
                        broadcastPhaseStartWarning(phase, minutesUntilStart, "minutes");
                        this.lastPhaseStartWarning.put(phase, currentTimeMillis);
                    }
                } else if (timeMillisUntilStart <= 60000L && timeMillisUntilStart > 30000L) {
                    if (secondsUntilStart % 30L == 0L && currentTimeMillis - lastWarningTime >= 1000L) {
                        broadcastPhaseStartWarning(phase, secondsUntilStart, "seconds");
                        this.lastPhaseStartWarning.put(phase, currentTimeMillis);
                    }
                } else if (timeMillisUntilStart <= 30000L && timeMillisUntilStart > 10000L) {
                    if (secondsUntilStart % 10L == 0L && currentTimeMillis - lastWarningTime >= 1000L) {
                        broadcastPhaseStartWarning(phase, secondsUntilStart, "seconds");
                        this.lastPhaseStartWarning.put(phase, currentTimeMillis);
                    }
                } else if (timeMillisUntilStart <= 5000L &&
                        secondsUntilStart > 0L && currentTimeMillis - lastWarningTime >= 1000L) {
                    if (secondsUntilStart <= 5L && secondsUntilStart > 0L)
                        broadcastPhaseStartWarning(phase, secondsUntilStart, "seconds");
                    this.lastPhaseStartWarning.put(phase, currentTimeMillis);
                }
                if (timeMillisUntilStart <= 60000L && timeMillisUntilStart > 59000L && currentTimeMillis - lastWarningTime >= 1000L) {
                    broadcastPhaseStartWarning(phase, 60L, "seconds");
                    this.lastPhaseStartWarning.put(phase, currentTimeMillis);
                }
            }
        }
    }

    private void broadcastPhaseStartWarning(Phase phase, long timeUntilStart, String timeUnit) {
        if (timeUntilStart <= 0L)
            return;
        Bukkit.broadcastMessage(this.mapPhasesFeature.prefix("The {0} &7Phase will start in {1} {2}!", phase.getDisplayName(), timeUntilStart, timeUnit));
        Bukkit.getOnlinePlayers().forEach(player -> player.sendTitle(new Title(
                StringUtil.color("&3&lMap Phase"),
                StringUtil.color("&fThe " + phase.getDisplayName() + " &fis &astarting&f in " + timeUntilStart + " " + timeUnit + "!"), 10, 60, 10)));
    }

    public void addPhase(Phase phase) {
        this.phases.put(phase.getInternalName(), phase);
        savePhasesToConfig();
    }

    public Optional<Phase> getCurrentPhase() {
        return Optional.ofNullable(this.currentPhase);
    }

    public Phase getPhase(String internalName) {
        return this.phases.get(internalName);
    }

    public Phase getCurrentPhase(LocalDateTime now) {
        return this.phases.values().stream()
                .filter(phase -> phase.isActive(now))
                .findFirst()
                .orElse(null);
    }

    public Map<String, Phase> getAllPhases() {
        return this.phases;
    }

    public void loadPhasesFromConfig() {
        YamlConfiguration yamlConfiguration = this.mapPhaseFile.getConfig();
        Map<String, Phase> loadedPhases = new HashMap<>();
        if (yamlConfiguration.contains("phases"))
            for (String key : yamlConfiguration.getConfigurationSection("phases").getKeys(false)) {
                String path = "phases." + key;
                String internalName = yamlConfiguration.getString(path + ".internalName");
                String displayName = yamlConfiguration.getString(path + ".displayName");
                Material material = Material.valueOf(yamlConfiguration.getString(path + ".material"));
                List<String> lore = yamlConfiguration.getStringList(path + ".lore");
                ChatColor color = ChatColor.valueOf(yamlConfiguration.getString(path + ".color"));
                LocalDateTime startTime = LocalDateTime.parse(yamlConfiguration.getString(path + ".startTime"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime endTime = LocalDateTime.parse(yamlConfiguration.getString(path + ".endTime"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                Phase phase = new Phase(internalName, displayName, material, lore, color, startTime, endTime);
                loadedPhases.put(internalName, phase);
            }
        this.phases = loadedPhases;
    }

    public void savePhasesToConfig() {
        YamlConfiguration yamlConfiguration = this.mapPhaseFile.getConfig();
        yamlConfiguration.set("phases", null);
        for (Phase phase : this.phases.values()) {
            String path = "phases." + phase.getInternalName();
            yamlConfiguration.set(path + ".internalName", phase.getInternalName());
            yamlConfiguration.set(path + ".displayName", phase.getDisplayName());
            yamlConfiguration.set(path + ".material", phase.getMaterial().toString());
            yamlConfiguration.set(path + ".lore", phase.getLore());
            yamlConfiguration.set(path + ".color", phase.getColor().name());
            yamlConfiguration.set(path + ".startTime", phase.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            yamlConfiguration.set(path + ".endTime", phase.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        this.mapPhaseFile.save();
    }
}


