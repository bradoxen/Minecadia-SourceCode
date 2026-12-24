package org.infusedpvp.features.types.event.citadel.data;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import com.google.common.base.Strings;
import com.google.common.util.concurrent.AtomicDouble;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketNotification;
import com.lunarclient.bukkitapi.object.LCWaypoint;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.iface.RelationParticipator;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.citadel.CitadelFeature;
import org.infusedpvp.features.types.event.citadel.event.CitadelCaptureEvent;
import org.infusedpvp.features.types.event.citadel.event.CitadelStartEvent;
import org.infusedpvp.lootbags.LootBagPlugin;

public class Citadel {
    protected LCWaypoint lcWaypoint;

    private final String name;

    private final AtomicDouble percentage;

    private ChatColor color;

    private boolean enabled;

    private Location hologramLocation;

    private FPlayer capper;

    private boolean running;

    private Hologram hologram;

    private TextLine[] hologramLines;

    public LCWaypoint getLcWaypoint() {
        return this.lcWaypoint;
    }

    public String getName() {
        return this.name;
    }

    public AtomicDouble getPercentage() {
        return this.percentage;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Location getHologramLocation() {
        return this.hologramLocation;
    }

    public FPlayer getCapper() {
        return this.capper;
    }

    public boolean isRunning() {
        return this.running;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public TextLine[] getHologramLines() {
        return this.hologramLines;
    }

    public Citadel(String name, ChatColor color) {
        this.name = name;
        this.color = color;
        this.enabled = true;
        this.percentage = new AtomicDouble();
        this.hologramLines = new TextLine[6];
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.name;
    }

    public void start() {
        CitadelFeature citadelFeature = FeatureManager.getInstance().getByClass(CitadelFeature.class);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(citadelFeature.prefix("The {0} Citadel &7has begun at ({1}, {2})!", getDisplayName(), this.hologramLocation.getBlockX(), this.hologramLocation.getBlockZ()));
        Bukkit.broadcastMessage(" ");
        LCPacketNotification lcNotification = new LCPacketNotification("The " + getName() + " Citadel has started.", Duration.ofSeconds(5L).toMillis(), "Info");
        if (this.hologram != null)
            for (Player player : Bukkit.getOnlinePlayers()) {
                LunarClientAPI.getInstance().sendWaypoint(player, this.lcWaypoint);
                LunarClientAPI.getInstance().sendPacket(player, lcNotification);
            }
        this.running = true;
        CitadelStartEvent citadelStartEvent = new CitadelStartEvent(this);
        citadelStartEvent.call();
    }

    public void end() {
        this.running = false;
        if (this.hologram != null && !this.hologram.isDeleted())
            this.hologram.delete();
        CitadelFeature citadelFeature = FeatureManager.getInstance().getByClass(CitadelFeature.class);
        Faction capper = getCappingFaction();
        if (this.percentage.get() >= 97.5D && capper != null) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                FPlayer otherFPlayer = FPlayers.getInstance().getByPlayer(other);
                other.sendMessage(" ");
                other.sendMessage(citadelFeature.prefix("{0} &7has captured the {1} Citadel&7!", capper.getTag(otherFPlayer), getDisplayName()));
                other.sendMessage(" ");
                other.sendMessage(citadelFeature.prefix("{0} &7has received &b500&7 points for capturing the {1} Citadel&7!", capper.getTag(otherFPlayer), getDisplayName()));
            }
            RunnableBuilder.bind(() -> {
                for (int i = 0; i < 4; i++) {
                    ItemStack itemStack = LootBagPlugin.getInstance().getManager().findLootBag("CHAMPION").getLootBag();
                    PlayerUtils.giveOrDropProtectedItem(this.capper.getPlayer(), itemStack, 120);
                }
                this.capper.getPlayer().sendMessage(citadelFeature.prefix("&7You have captured this citadel!"));
            }).runSync();
        }
        CitadelCaptureEvent event = new CitadelCaptureEvent(this, capper, this.capper.getPlayer());
        event.call();
        citadelFeature.setCitadel(null);
        if (this.lcWaypoint != null)
            Bukkit.getOnlinePlayers().forEach(player -> LunarClientAPI.getInstance().removeWaypoint(player, this.lcWaypoint));
        this.running = false;
        saveLastRunTime();
    }

    private void saveLastRunTime() {
        long currentTime = System.currentTimeMillis();
        CitadelFeature citadelFeature = FeatureManager.getInstance().getByClass(CitadelFeature.class);
        citadelFeature.getCitadelFile().getConfig().set("lastRunTime", currentTime);
        citadelFeature.getCitadelFile().getConfig().set("nextRunTime", currentTime + TimeUnit.DAYS.toMillis(2L));
        citadelFeature.getCitadelFile().save();
    }

    public Faction getCappingFaction() {
        return (this.capper != null) ? this.capper.getFaction() : null;
    }

    public void checkCapper() {
        if (this.capper == null)
            return;
        CitadelFeature citadelFeature = FeatureManager.getInstance().getByClass(CitadelFeature.class);
        if (!this.capper.hasFaction() || citadelFeature.getCitadel(this.capper.getPlayer().getLocation()) == null) {
            this.capper = null;
            this.percentage.set(0.0D);
        }
    }

    public void updateHologram() {
        if (this.hologramLocation == null)
            return;
        if (this.hologramLocation.getWorld() == null)
            return;
        if (this.hologram == null || this.hologram.isDeleted()) {
            RunnableBuilder.bind(() -> {
                this.hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), this.hologramLocation);
                IntStream.range(0, this.hologramLines.length).forEach(i ->
                        this.hologramLines[i] = this.hologram.appendTextLine(" "));
            }).runSync();
            return;
        }
        Faction faction = getCappingFaction();
        this.hologramLines[0].setText(StringUtil.colorFormat("{0} &7&lCitadel", getDisplayName()));
        this.hologramLines[1].setText(StringUtil.colorFormat("&8&m------------------------------"));
        this.hologramLines[2].setText(StringUtil.colorFormat("&7Capper: &a{0}", (faction != null) ? faction.getTag() : "None"));
        this.hologramLines[3].setText(StringUtil.colorFormat("&7Percentage: {0}{1}%", (this.percentage.get() == 0.0D) ? ChatColor.RED : ChatColor.GREEN, String.format("%.2f", this.percentage.get())));
        this.hologramLines[4].setText(StringUtil.colorFormat("&7[" + getProgressBar(this.percentage.intValue(), 100, 24, "■", ChatColor.GREEN, ChatColor.RED) + "&7]"));
        this.hologramLines[5].setText(StringUtil.colorFormat("&8&m-------------------------------"));
    }

    public Citadel setColor(ChatColor color) {
        this.color = color;
        return this;
    }

    public Citadel setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public Citadel setHologramLocation(Location location) {
        if (location == null)
            return this;
        this.hologramLocation = location;
        return this;
    }

    public void setCapper(FPlayer capper) {
        this.capper = capper;
        if (capper != null) {
            CitadelFeature citadelFeature = FeatureManager.getInstance().getByClass(CitadelFeature.class);
            this.capper.getFaction().sendMessage(citadelFeature.prefix("{0} &7has started capping the {1} Citadel&7. Go help them!", capper.describeTo(this.capper.getFaction()), getDisplayName()));
        }
    }

    public Citadel setRunning(boolean running) {
        this.running = running;
        return this;
    }

    public Citadel setHologram(Hologram hologram) {
        this.hologram = hologram;
        return this;
    }

    public Citadel setHologramLines(TextLine[] hologramLines) {
        this.hologramLines = hologramLines;
        return this;
    }

    public Citadel setLcWaypoint(LCWaypoint lcWaypoint) {
        this.lcWaypoint = lcWaypoint;
        return this;
    }

    public String getProgressBar(int current, int max, int totalBars, String symbol, ChatColor completedColor, ChatColor notCompletedColor) {
        float percent = current / max;
        int progressBars = (int) (totalBars * percent);
        return Strings.repeat(completedColor + symbol, progressBars) + Strings.repeat(notCompletedColor + symbol, totalBars - progressBars);
    }
}


