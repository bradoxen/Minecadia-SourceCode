package org.infusedpvp.features.types.event.stronghold.data;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketNotification;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;

public class Stronghold {
    private final String internal;

    private final ChatColor color;

    private ItemStack displayMaterial;

    private String description;

    private List<String> buffs;

    private int slot;

    private Faction controller;

    private double percentage;

    private long timeCaptured;

    private long lastMessage;

    private Set<FPlayer> players;

    private Set<Faction> attacking;

    private Location hologramLoc;

    private Hologram hologram;

    private TextLine[] lines;

    private Map<Location, StrongholdBlock> strongholdBlockMap;

    private Set<Location> placedBlockSet;

    public void setDisplayMaterial(ItemStack displayMaterial) {
        this.displayMaterial = displayMaterial;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setBuffs(List<String> buffs) {
        this.buffs = buffs;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public void setController(Faction controller) {
        this.controller = controller;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public void setTimeCaptured(long timeCaptured) {
        this.timeCaptured = timeCaptured;
    }

    public void setLastMessage(long lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setPlayers(Set<FPlayer> players) {
        this.players = players;
    }

    public void setAttacking(Set<Faction> attacking) {
        this.attacking = attacking;
    }

    public void setHologramLoc(Location hologramLoc) {
        this.hologramLoc = hologramLoc;
    }

    public void setHologram(Hologram hologram) {
        this.hologram = hologram;
    }

    public void setLines(TextLine[] lines) {
        this.lines = lines;
    }

    public void setStrongholdBlockMap(Map<Location, StrongholdBlock> strongholdBlockMap) {
        this.strongholdBlockMap = strongholdBlockMap;
    }

    public void setPlacedBlockSet(Set<Location> placedBlockSet) {
        this.placedBlockSet = placedBlockSet;
    }

    public String getInternal() {
        return this.internal;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public ItemStack getDisplayMaterial() {
        return this.displayMaterial;
    }

    public String getDescription() {
        return this.description;
    }

    public List<String> getBuffs() {
        return this.buffs;
    }

    public int getSlot() {
        return this.slot;
    }

    public Faction getController() {
        return this.controller;
    }

    public double getPercentage() {
        return this.percentage;
    }

    public long getTimeCaptured() {
        return this.timeCaptured;
    }

    public long getLastMessage() {
        return this.lastMessage;
    }

    public Set<FPlayer> getPlayers() {
        return this.players;
    }

    public Set<Faction> getAttacking() {
        return this.attacking;
    }

    public Location getHologramLoc() {
        return this.hologramLoc;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public TextLine[] getLines() {
        return this.lines;
    }

    public Map<Location, StrongholdBlock> getStrongholdBlockMap() {
        return this.strongholdBlockMap;
    }

    public Set<Location> getPlacedBlockSet() {
        return this.placedBlockSet;
    }

    public Stronghold(String name, ChatColor color, ItemStack displayItem) {
        this.internal = name;
        this.color = color;
        this.displayMaterial = displayItem;
        this.percentage = 0.0D;
        this.players = Sets.newHashSet();
        this.attacking = Sets.newHashSet();
        this.lastMessage = System.currentTimeMillis();
        this.hologramLoc = Bukkit.getWorld("world").getSpawnLocation();
        this.lines = new TextLine[8];
        this.strongholdBlockMap = Maps.newHashMap();
        this.placedBlockSet = Sets.newHashSet();
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.internal;
    }

    public StrongholdStatus getStatus() {
        if (this.controller == null)
            return this.attacking.isEmpty() ? StrongholdStatus.NEUTRAL : ((this.attacking.size() == 1) ? ((this.percentage >= 0.0D) ? StrongholdStatus.CONTROLLING : StrongholdStatus.NEUTRALIZING) : StrongholdStatus.CONTESTED);
        boolean challenging = isChallenging();
        if (!this.attacking.isEmpty() && challenging)
            return StrongholdStatus.CONTESTED;
        if (this.attacking.isEmpty() && challenging)
            return (this.percentage > 0.0D) ? StrongholdStatus.CONTROLLED : StrongholdStatus.CONTROLLING;
        return this.attacking.isEmpty() ? StrongholdStatus.CONTROLLED : StrongholdStatus.NEUTRALIZING;
    }

    public void updatePercentage() {
        StrongholdStatus strongholdStatus = getStatus();
        switch (strongholdStatus) {
            case CONTROLLED:
            case CONTROLLING:
                if (this.percentage + 0.1D > 100.0D) {
                    setPercentage(100.0D);
                } else {
                    setPercentage(getPercentage() + 0.1D);
                }
                break;
            case NEUTRAL:
            case NEUTRALIZING:
                if (this.percentage - 0.1D < 0.0D) {
                    setPercentage(0.0D);
                } else {
                    setPercentage(getPercentage() - 0.1D);
                }
                break;
        }
        if (this.percentage <= 0.0D || this.percentage >= 100.0D)
            return;
        if (this.percentage % 20.0D == 0.0D) {
            String message;
            if (System.currentTimeMillis() - this.lastMessage < 20000L)
                return;
            StrongholdFeature strongholdSystem = FeatureManager.getInstance().getByClass(StrongholdFeature.class);
            if (strongholdStatus == StrongholdStatus.CONTROLLED || strongholdStatus == StrongholdStatus.CONTROLLING) {
                message = strongholdSystem.prefix("The {0} Stronghold &7has reached &a{1}%&7! Don't let anyone else control it!", getDisplayName(), String.format("%.2f", this.percentage));
            } else {
                message = strongholdSystem.prefix("The {0} Stronghold &7is being neutralized and is now at &a{1}%&7! Be the one to control it.", getDisplayName(), String.format("%.2f", this.percentage));
            }
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(message);
            Bukkit.broadcastMessage(" ");
            this.lastMessage = System.currentTimeMillis();
        }
    }

    public void updateController() {
        if (this.attacking.size() != 1)
            return;
        setController(Lists.newArrayList(this.attacking).get(0));
        if (this.controller != null)
            this.attacking.remove(this.controller);
    }

    public void setController(Faction controller, boolean onlySet) {
        StrongholdFeature strongholdSystem = FeatureManager.getInstance().getByClass(StrongholdFeature.class);
        if (!onlySet) {
            if (controller != null && strongholdSystem.getManager().canControlStronghold(controller)) {
                for (Player other : Bukkit.getOnlinePlayers()) {
                    FPlayer player = FPlayers.getInstance().getByPlayer(other);
                    other.sendMessage(" ");
                    other.sendMessage(strongholdSystem.prefix("{0} &7has captured the {1} Stronghold.", controller.getTag(player), getDisplayName()));
                    other.sendMessage(" ");
                }
                LCPacketNotification lcNotification = new LCPacketNotification(controller.getTag() + " has captured the " + getInternal() + " Stronghold. Attack them!", Duration.ofSeconds(5L).toMillis(), "Info");
                Bukkit.getOnlinePlayers().forEach(player -> LunarClientAPI.getInstance().sendPacket(player, lcNotification));
                cleanup();
                this.timeCaptured = System.currentTimeMillis();
            }
        } else if (controller != null) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                FPlayer player = FPlayers.getInstance().getByPlayer(other);
                other.sendMessage(" ");
                other.sendMessage(strongholdSystem.prefix("{0} &7has lost control of the {1} Stronghold.", controller.getTag(player), getDisplayName()));
                other.sendMessage(" ");
            }
        }
        setController(controller);
    }

    public long getTimeSinceCapture() {
        if (this.timeCaptured == 0L)
            return 0L;
        return System.currentTimeMillis() - this.timeCaptured;
    }

    public void updateAttackers() {
        this.attacking.removeIf(attacker -> this.players.stream().noneMatch(player -> (player.getFaction() == attacker)));
        for (FPlayer player : this.players) {
            Faction faction = player.getFaction();
            if (this.controller != null && this.controller == faction)
                continue;
            this.attacking.add(faction);
        }
    }

    public void checkOld() {
        StrongholdFeature strongholdSystem = FeatureManager.getInstance().getByClass(StrongholdFeature.class);
        this.players.removeIf(player -> {
            Player actual = player.getPlayer();
            if (actual == null || !actual.isOnline())
                return true;
            Stronghold stronghold = strongholdSystem.getManager().getStronghold(actual.getLocation());
            return (stronghold != this);
        });
        this.attacking.removeIf(attacker -> this.players.stream().noneMatch(player -> (player.getFaction() == attacker)));
    }

    public void updateHologram() {
        if (this.hologramLoc == null)
            return;
        if (this.hologram == null || this.hologram.isDeleted()) {
            RunnableBuilder.bind(() -> {
                setHologram(HologramsAPI.createHologram(FeaturesPlugin.getInstance(), this.hologramLoc));
                IntStream.range(0, this.lines.length).forEach(i -> this.lines[i] = this.hologram.appendTextLine(" "));
            }).runSync();
            return;
        }
        StrongholdStatus status = getStatus();
        this.lines[0].setText(StringUtil.colorFormat("{0} &7&lStronghold", getDisplayName()));
        this.lines[1].setText(StringUtil.colorFormat("&8&m------------------------------"));
        this.lines[2].setText(StringUtil.colorFormat("&7Status: {0}", status.getDisplayName()));
        this.lines[3].setText(StringUtil.colorFormat("&7Controller: &a{0}", (this.controller != null) ? this.controller.getTag() : "None"));
        if (this.attacking.isEmpty()) {
            this.lines[4].setText(StringUtil.colorFormat("&7Attacker: &cNone"));
        } else {
            this.lines[4].setText(StringUtil.colorFormat("&7Attacker{0}: {1}", (this.attacking.size() == 1) ? "" : "s", this.attacking.stream().map(faction -> "&c" + faction.getTag()).collect(Collectors.joining("&f,"))));
        }
        this.lines[5].setText(StringUtil.colorFormat("&7Percentage: {0}{1}%", (this.percentage == 0.0D) ? ChatColor.RED : ChatColor.GREEN, String.format("%.2f", this.percentage)));
        this.lines[6].setText(StringUtil.colorFormat("&7[" + getProgressBar((int) this.percentage, 100, 24, "■", ChatColor.GREEN, ChatColor.RED) + "&7]"));
        this.lines[7].setText(StringUtil.colorFormat("&8&m-------------------------------"));
    }

    public void cleanup() {
        this.placedBlockSet.forEach(location -> location.getBlock().setType(Material.AIR));
        for (Location location : this.strongholdBlockMap.keySet()) {
            StrongholdBlock block = this.strongholdBlockMap.get(location);
            if (block == null)
                continue;
            if (!block.isValid(location.getBlock()))
                location.getBlock().setType(block.getM());
            block.resetDurability();
        }
        this.strongholdBlockMap.clear();
        this.placedBlockSet.clear();
    }

    public boolean isChallenging() {
        return (this.controller != null && this.players.stream().anyMatch(fPlayer -> fPlayer.getFaction().getId().equals(this.controller.getId())));
    }

    public void applyPassiveEffects(Faction faction) {
    }

    public String getProgressBar(int current, int max, int totalBars, String symbol, ChatColor completedColor, ChatColor notCompletedColor) {
        float percent = current / max;
        int progressBars = (int) (totalBars * percent);
        return Strings.repeat(completedColor + symbol, progressBars) + Strings.repeat(notCompletedColor + symbol, totalBars - progressBars);
    }
}


