package org.infusedpvp.features.types.event.outpost;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import com.google.common.collect.ImmutableSet;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.sk89q.worldguard.bukkit.BukkitUtil;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.outpost.data.Outpost;
import org.infusedpvp.features.types.event.outpost.data.OutpostFile;
import org.infusedpvp.features.types.event.outpost.outposts.EquinoxOutpost;
import org.infusedpvp.features.types.event.outpost.outposts.FactionOutpost;
import org.infusedpvp.features.types.event.outpost.outposts.PvPOutpost;

public class OutpostFeature extends Feature {
    public Map<String, Outpost> getOutposts() {
        return this.outposts;
    }

    public Map<UUID, Cooldown> getDeathbanned() {
        return this.deathbanned;
    }

    public OutpostFile getOutpostFile() {
        return this.outpostFile;
    }

    public Set<String> getWorldNames() {
        return this.worldNames;
    }

    public OutpostFeature() {
        super("Outposts", "&5&lOutposts &8➼ &7");
    }

    private final Map<String, Outpost> outposts = new HashMap<>();

    private final Map<UUID, Cooldown> deathbanned = new HashMap<>();

    private final OutpostFile outpostFile = new OutpostFile();

    private final Set<String> worldNames = ImmutableSet.of("world_outpost");

    public void onEnable() {
        //registerOutpost(new EquinoxOutpost());

        registerOutpost(new FactionOutpost());
        registerOutpost(new PvPOutpost());

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(Outpost.class, c -> {
            String arg = c.popFirstArg();
            Outpost outpost = this.outposts.get(arg.toLowerCase());
            if (outpost != null)
                return outpost;
            throw new InvalidCommandArgument(prefix("&cThe outpost '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("outposts", c -> this.outposts.values().stream().map(Outpost::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new OutpostCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new OutpostsCommand(this));

        if (Bukkit.getWorld("world_outpost") != null && Bukkit.getWorld("world_outpost2") != null) {
            registerListener(new OutpostListener(this));
            RunnableBuilder.bind(new OutpostTask(this)).runAsyncTimer(200L, 5L);
        }
    }

    public void onDisable() {
        saveOutposts();
        this.deathbanned.clear();
    }

    private void registerOutpost(Outpost outpost) {
        boolean enabled = this.outpostFile.getBoolean("outposts." + outpost.getName().toLowerCase() + ".enabled", false);
        String controllerId = this.outpostFile.getString("outposts." + outpost.getName().toLowerCase() + ".controller", null);
        double percentage = this.outpostFile.getDouble("outposts." + outpost.getName().toLowerCase() + ".percentage", 0.0D);
        long timeCaptured = this.outpostFile.getLong("outposts." + outpost.getName().toLowerCase() + ".timeCaptured", 0L);

        if (controllerId != null)
            RunnableBuilder.bind(() -> {
                Faction controller = Factions.getInstance().getFactionById(controllerId);
                if (controller != null) {
                    outpost.setController(controller, true);
                    outpost.getPercentage().set(percentage);
                    outpost.setTimeCaptured(timeCaptured);
                }
            }).runSyncLater(200L);

        outpost.setEnabled(enabled);
        this.outposts.put(outpost.getName().toLowerCase(), outpost);
    }

    private void saveOutposts() {
        for (Outpost outpost : this.outposts.values()) {
            YamlConfiguration config = this.outpostFile.getConfig();

            config.set("outposts." + outpost.getName().toLowerCase() + ".enabled", outpost.isEnabled());
            config.set("outposts." + outpost.getName().toLowerCase() + ".controller", (outpost.getController() == null) ? null : outpost.getController().getId());
            config.set("outposts." + outpost.getName().toLowerCase() + ".percentage", outpost.getPercentage().get());
            config.set("outposts." + outpost.getName().toLowerCase() + ".timeCaptured", outpost.getTimeCaptured());

            this.outpostFile.save();
        }
    }

    public List<Outpost> getEnabledOutposts() {
        return this.outposts.values().stream()
                .filter(Outpost::isEnabled)
                .collect(Collectors.toList());
    }

    public Outpost getControllingOutpost(Player player) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);

        if (!fPlayer.hasFaction())
            return null;

        return getControllingOutpost(fPlayer.getFactionId());
    }

    public Outpost getControllingOutpost(Faction faction) {
        return getControllingOutpost(faction.getId());
    }

    public Outpost getControllingOutpost(String factionId) {
        return getEnabledOutposts().stream()
                .filter(outpost -> (outpost.getController() != null && outpost.getController().getId().equals(factionId)))
                .findFirst()
                .orElse(null);
    }

    public boolean isControlling(Player player, String outpostName) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);

        if (!fPlayer.hasFaction())
            return false;

        return isControlling(fPlayer.getFactionId(), outpostName);
    }

    public boolean isControlling(Faction faction, String outpostName) {
        return isControlling(faction.getId(), outpostName);
    }

    public boolean isControlling(String factionId, String outpostName) {
        Outpost outpost = getControllingOutpost(factionId);
        return (outpost != null && outpost.getName().equalsIgnoreCase(outpostName));
    }

    public boolean hasHeldFor(Player player, String outpostName, long time, TimeUnit timeUnit) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (!fPlayer.hasFaction())
            return false;

        return hasHeldFor(fPlayer.getFactionId(), outpostName, time, timeUnit);
    }

    public boolean hasHeldFor(Faction faction, String outpostName, long time, TimeUnit timeUnit) {
        return hasHeldFor(faction.getId(), outpostName, time, timeUnit);
    }

    public boolean hasHeldFor(String factionId, String outpostName, long time, TimeUnit timeUnit) {
        Outpost outpost = getControllingOutpost(factionId);
        if (outpost == null || !outpost.getName().equalsIgnoreCase(outpostName))
            return false;

        return (outpost.getTimeSinceCapture() >= timeUnit.toMillis(time));
    }

    public boolean inWorld(Location location) {
        return hasWorld(location.getWorld());
    }

    public boolean hasWorld(World world) {
        return this.worldNames.contains(world.getName());
    }

    public Outpost getOutpost(Location location) {
        if (!inWorld(location))
            return null;

        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));

        return this.outposts.values().stream()
                .filter(outpost -> regions.contains(outpost.getName().toLowerCase()))
                .findFirst()
                .orElse(null);
    }

    public Outpost getOutpostZone(Location location) {
        if (!inWorld(location))
            return null;

        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));

        return this.outposts.values().stream()
                .filter(outpost -> regions.contains(outpost.getName().toLowerCase() + "_zone"))
                .findFirst()
                .orElse(null);
    }

    public Outpost getOutpostSafezone(Location location) {
        if (!inWorld(location))
            return null;

        WorldGuardPlugin worldGuard = WorldGuardPlugin.inst();
        RegionManager regionManager = worldGuard.getRegionManager(location.getWorld());
        List<String> regions = regionManager.getApplicableRegionsIDs(BukkitUtil.toVector(location));

        return this.outposts.values().stream()
                .filter(outpost -> (regions.contains(outpost.getName().toLowerCase() + "_safezone") || regions.contains(outpost.getName().toLowerCase())))
                .findFirst()
                .orElse(null);
    }
}


