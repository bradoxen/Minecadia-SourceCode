package org.infusedpvp.features.types.event.dtc;

import co.aikar.commands.InvalidCommandArgument;
import com.sk89q.worldguard.bukkit.BukkitUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.dtc.data.DTCFile;
import org.infusedpvp.features.types.event.dtc.data.DestroyTheCore;

public class DTCFeature extends Feature implements Listener {
    private final Map<String, DestroyTheCore> cores = new HashMap<>();

    private DestroyTheCore core;

    private DTCFile dtcFile;

    private long nextCore;

    public Map<String, DestroyTheCore> getCores() {
        return this.cores;
    }

    public DestroyTheCore getCore() {
        return this.core;
    }

    public void setCore(DestroyTheCore core) {
        this.core = core;
    }

    public void setDtcFile(DTCFile dtcFile) {
        this.dtcFile = dtcFile;
    }

    public DTCFile getDtcFile() {
        return this.dtcFile;
    }

    public void setNextCore(long nextCore) {
        this.nextCore = nextCore;
    }

    public long getNextCore() {
        return this.nextCore;
    }

    public DTCFeature() {
        super("DTC", "&9&lDestroy The Core &8➼ &7");
    }

    public void onEnable() {
        this.dtcFile = new DTCFile();

        RunnableBuilder.bind(() -> {
            if (BukkitUtil.getOnlinePlayers().size() < 5)
                return;
            if (this.core == null && this.nextCore <= System.currentTimeMillis()) {
                DestroyTheCore newCore = getRandomCore();
                this.core = new DestroyTheCore(newCore.getName(), newCore.getColor()).setBlockToMine(newCore.getToBreak()).setHologramLocation(newCore.getHoloLocation());
                this.core.start();
            }
        }).runAsyncTimer(400L, 20L);

        this.nextCore = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L);
        loadCores();

        registerListener(this);
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(DestroyTheCore.class, c -> {
            String arg = c.popFirstArg();
            DestroyTheCore core = this.cores.get(arg.toLowerCase());
            if (core != null)
                return core;
            throw new InvalidCommandArgument(prefix("&cThe DTC '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("cores", c -> this.cores.values().stream().map(DestroyTheCore::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new DTCCommand(this));
    }

    public void onDisable() {
        if (this.core != null)
            this.core.end();

        saveCores();
    }

    public DestroyTheCore getByName(String name) {
        return this.cores.get(name.toLowerCase());
    }

    private void loadCores() {
        ConfigurationSection section = this.dtcFile.getConfig().getConfigurationSection("cores");
        if (section != null)
            for (String key : section.getKeys(false)) {
                String name = section.getString(key + ".name");
                ChatColor color = ChatColor.valueOf(section.getString(key + ".color"));
                String locString = section.getString(key + ".block", null);
                Location blockLocation = (locString == null) ? null : LocUtil.deserializeLocation(locString);
                this.cores.put(name.toLowerCase(), new DestroyTheCore(name, color).setBlockToMine((blockLocation != null) ? blockLocation.getBlock() : null).setHologramLocation((blockLocation != null) ? blockLocation.clone().add(0.5D, 3.0D, 0.5D) : null));
            }
    }

    private void saveCores() {
        for (DestroyTheCore core : this.cores.values()) {
            YamlConfiguration config = this.dtcFile.getConfig();
            config.set("cores." + core.getName().toLowerCase() + ".name", core.getName());
            config.set("cores." + core.getName().toLowerCase() + ".color", core.getColor().name());
            if (core.getHoloLocation() != null)
                config.set("cores." + core.getName().toLowerCase() + ".block", LocUtil.serializeLocation(core.getToBreak().getLocation()));
            this.dtcFile.save();
        }
    }

    public DestroyTheCore getRandomCore() {
        ArrayList<DestroyTheCore> cores = new ArrayList<>(this.cores.values());
        return cores.get(RandomUtil.getRandInt(0, cores.size() - 1));
    }

    @EventHandler
    public void onBlockBreakEvent(BlockBreakEvent event) {
        if (this.core == null)
            return;

        if (event.getBlock().getType() != Material.OBSIDIAN)
            return;

        if (!event.getBlock().hasMetadata("activeDTC"))
            return;

        Player player = event.getPlayer();

        this.core.handleMine(player);
        event.setCancelled(true);
    }
}


