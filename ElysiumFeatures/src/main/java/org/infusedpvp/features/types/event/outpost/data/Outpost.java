package org.infusedpvp.features.types.event.outpost.data;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import com.google.common.util.concurrent.AtomicDouble;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketNotification;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.types.KothSet;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.outpost.OutpostFeature;

public abstract class Outpost {
    private final String name;

    private final ChatColor color;

    private final AtomicDouble percentage;

    private Faction controller;

    private long timeCaptured;

    private Set<FPlayer> players;

    private Set<Faction> attacking;

    private Hologram hologram;

    private boolean enabled;

    private TextLine[] hologramLines;

    private long lastMessage;

    public void setTimeCaptured(long timeCaptured) {
        this.timeCaptured = timeCaptured;
    }

    public void setPlayers(Set<FPlayer> players) {
        this.players = players;
    }

    public void setAttacking(Set<Faction> attacking) {
        this.attacking = attacking;
    }

    public void setHologram(Hologram hologram) {
        this.hologram = hologram;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setHologramLines(TextLine[] hologramLines) {
        this.hologramLines = hologramLines;
    }

    public void setLastMessage(long lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getName() {
        return this.name;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public AtomicDouble getPercentage() {
        return this.percentage;
    }

    public Faction getController() {
        return this.controller;
    }

    public long getTimeCaptured() {
        return this.timeCaptured;
    }

    public Set<FPlayer> getPlayers() {
        return this.players;
    }

    public Set<Faction> getAttacking() {
        return this.attacking;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public TextLine[] getHologramLines() {
        return this.hologramLines;
    }

    public long getLastMessage() {
        return this.lastMessage;
    }

    public Outpost(String name, ChatColor color) {
        this.name = name;
        this.color = color;
        this.percentage = new AtomicDouble();
        this.players = new HashSet<>();
        this.attacking = new HashSet<>();
        this.hologramLines = new TextLine[8];
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.name;
    }

    public OutpostStatus getStatus() {
        if (this.controller != null) {
            boolean challenging = isChallenging();
            if (!this.attacking.isEmpty() && challenging)
                return OutpostStatus.CONTESTED;
            if (this.attacking.isEmpty() && challenging)
                return (this.percentage.get() > 0.0D) ? OutpostStatus.CONTROLLED : OutpostStatus.CONTROLLING;
            return !this.attacking.isEmpty() ? OutpostStatus.NEUTRALIZING : OutpostStatus.CONTROLLED;
        }
        return this.attacking.isEmpty() ? OutpostStatus.NEUTRAL : ((this.attacking.size() == 1) ? ((this.percentage.get() >= 0.0D) ? OutpostStatus.CONTROLLING : OutpostStatus.NEUTRALIZING) : OutpostStatus.CONTESTED);
    }

    public void updatePercentage() {
        OutpostStatus status = getStatus();

        switch (status) {
            case CONTROLLED:
            case CONTROLLING:
                if (this.percentage.get() < 100.0D &&
                        this.percentage.addAndGet(0.1D) > 100.0D)
                    this.percentage.set(100.0D);

                if (this.percentage.get() > 0.0D && this.percentage.get() % 20.0D == 0.0D && this.percentage.get() < 100.0D) {
                    if (System.currentTimeMillis() - this.lastMessage < 12000L)
                        return;

                    OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
                    Bukkit.broadcastMessage(" ");
                    Bukkit.broadcastMessage(outpostFeature.prefix("The {0} Outpost &7has reached &a{1}%&7! Don't let anyone else control it!", getDisplayName(), String.format("%.2f", this.percentage.get())));
                    Bukkit.broadcastMessage(" ");
                    this.lastMessage = System.currentTimeMillis();
                }
                break;
            case NEUTRAL:
            case NEUTRALIZING:
                if (this.percentage.get() > 0.0D &&
                        this.percentage.addAndGet(-0.1D) < 0.0D)

                    this.percentage.set(0.0D);
                if (this.percentage.get() > 0.0D && this.percentage.get() % 20.0D == 0.0D && this.percentage.get() < 100.0D) {
                    if (System.currentTimeMillis() - this.lastMessage < 12000L)
                        return;
                    OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
                    Bukkit.broadcastMessage(" ");
                    Bukkit.broadcastMessage(outpostFeature.prefix("The {0} Outpost &7is being neutralized and is now at &a{1}%&7! Be the one to control it.", getDisplayName(), String.format("%.2f", this.percentage.get())));
                    Bukkit.broadcastMessage(" ");
                    this.lastMessage = System.currentTimeMillis();
                }
                break;
        }
    }

    public void updateController() {
        if (this.attacking.size() != 1)
            return;
        setController(new ArrayList<Faction>(this.attacking).get(0));
        if (this.controller != null)
            removeAttacker(this.controller);
    }

    public void setController(Faction controller) {
        setController(controller, false);
    }

    public void setController(Faction controller, boolean onlySet) {
        if (!onlySet) {
            OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
            if (controller != null) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
                    player.sendMessage(" ");
                    player.sendMessage(outpostFeature.prefix("{0} &7has captured the {1} Outpost&7. Attack them!", controller.getTag(fPlayer), getDisplayName()));
                    player.sendMessage(" ");
                }
                LCPacketNotification lcNotification = new LCPacketNotification(controller.getTag() + " has captured the " + getName() + " Outpost Attack them!", Duration.ofSeconds(5L).toMillis(), "Info");
                Bukkit.getOnlinePlayers().forEach(player ->
                        LunarClientAPI.getInstance().sendPacket(player, lcNotification));
                this.timeCaptured = System.currentTimeMillis();
                onCapture(controller);
            } else if (this.controller != null) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
                    player.sendMessage(" ");
                    player.sendMessage(outpostFeature.prefix("{0} &7has lost control of the {1} Outpost&7. Capture it now!", this.controller.getTag(fPlayer), getDisplayName()));
                    player.sendMessage(" ");
                }
            }
        }
        this.controller = controller;
    }

    public long getTimeSinceCapture() {
        if (this.timeCaptured == 0L)
            return 0L;
        return System.currentTimeMillis() - this.timeCaptured;
    }

    public void updateAttackers() {
        this.attacking.removeIf(attacker -> this.players.stream().noneMatch(fPlayer -> (fPlayer.getFaction() == attacker)));
        for (FPlayer fPlayer : this.players) {
            Faction faction = fPlayer.getFaction();
            if (this.controller != null && faction == this.controller)
                continue;
            addAttacker(faction);
        }
    }

    public void checkOld() {
        OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
        this.players.removeIf(fPlayer -> {
            Player player = fPlayer.getPlayer();
            if (player == null || !player.isOnline())
                return true;
            Outpost outpost = outpostFeature.getOutpostZone(fPlayer.getPlayer().getLocation());
            return (outpost != this);
        });
        this.attacking.removeIf(attacker -> this.players.stream().noneMatch(fPlayer -> (fPlayer.getFaction() == attacker)));
    }

    public void updateHologram() {
        Location hologramLocation = getHologramLocation();

        if (hologramLocation == null)
            return;

        if (this.hologram == null || this.hologram.isDeleted()) {
            RunnableBuilder.bind(() -> {
                this.hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), hologramLocation);
                IntStream.range(0, this.hologramLines.length).forEach(i -> this.hologramLines[i] = this.hologram.appendTextLine(" "));
            }).runSync();

            return;
        }

        OutpostStatus status = getStatus();

        this.hologramLines[0].setText(StringUtil.colorFormat("{0} &7&lOutpost", getDisplayName()));
        this.hologramLines[1].setText(StringUtil.colorFormat("&8&m------------------------------"));
        this.hologramLines[2].setText(StringUtil.colorFormat("&7Status: {0}", status.getDisplayName()));

        this.hologramLines[3].setText(StringUtil.colorFormat("&7Controller: &a{0}", (this.controller != null) ? this.controller.getTag() : "None"));
        if (this.attacking.isEmpty()) {
            this.hologramLines[4].setText(StringUtil.colorFormat("&7Attacker: &cNone"));
        } else {
            this.hologramLines[4].setText(StringUtil.colorFormat("&7Attacker{0}: {1}", (this.attacking.size() == 1) ? "" : "s", this.attacking.stream().map(faction -> "&c" + faction.getTag()).collect(Collectors.joining("&f,"))));
        }

        this.hologramLines[5].setText(StringUtil.colorFormat("&7Percentage: {0}{1}%", (this.percentage.get() == 0.0D) ? ChatColor.RED : ChatColor.GREEN, String.format("%.2f", this.percentage.get())));
        this.hologramLines[6].setText(StringUtil.colorFormat("&7[{0}&7]", StringUtil.getProgressBar(Math.min(this.percentage.intValue(), 100), 100, 24, "■", ChatColor.GREEN, ChatColor.RED)));
        this.hologramLines[7].setText(StringUtil.colorFormat("&8&m-------------------------------"));
    }

    public boolean addAttacker(Faction faction) {
        return this.attacking.add(faction);
    }

    public boolean removeAttacker(Faction faction) {
        return this.attacking.remove(faction);
    }

    public boolean addPlayer(FPlayer fPlayer) {
        return this.players.add(fPlayer);
    }

    public boolean removePlayer(FPlayer fPlayer) {
        return this.players.remove(fPlayer);
    }

    public boolean hasPlayer(FPlayer fPlayer) {
        return this.players.contains(fPlayer);
    }

    public boolean isChallenging() {
        if (this.controller == null)
            return false;
        return this.players.stream().anyMatch(fPlayer -> fPlayer.getFaction().getId().equals(this.controller.getId()));
    }

    public void checkTimeCaptured() {
    }

    public double getDamageReduction() {
        return -1.0D;
    }

    public double getSellMultiplier() {
        return -1.0D;
    }

    public double getDamageMultiplier() {
        return -1.0D;
    }

    public void applyPassiveReduction(Player player) {
    }

    public abstract String getDescription();

    public abstract Rarity getHighestRarity();

    public abstract Location getSpawnLocation();

    public abstract Location getHologramLocation();

    public abstract int getDisplaySlot();

    public abstract ItemStack getDisplayStack();

    public abstract List<String> getDisplayLimits();

    public abstract List<String> getDisplayRewards();

    public abstract void onCapture(Faction paramFaction);
}


