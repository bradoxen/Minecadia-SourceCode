package org.infusedpvp.features.types.event.dtc.data;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import com.google.common.collect.ImmutableList;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketNotification;
import com.lunarclient.bukkitapi.object.LCWaypoint;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.DedicatedPlayerList;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockBreakAnimation;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.types.KothSet;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.dtc.DTCFeature;
import org.infusedpvp.features.types.event.dtc.task.DTCRehealTask;
import org.infusedpvp.features.utils.ColorUtils;
import org.infusedpvp.features.utils.ProgressBarUtils;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.LootBag;

public class DestroyTheCore {
    private int taskId;

    private Cooldown cooldown;

    private long lastBreak;

    private Block toBreak;

    private FPlayer lastBreaker;

    private TextLine[] lines;

    private Location holoLocation;

    private Hologram hologram;

    private LCWaypoint waypoint;

    private ChatColor color;

    float lastMessage = 0.0F;

    private final AtomicInteger timesToMine;

    private final String name;

    public void setLastMessage(float lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setColor(ChatColor color) {
        this.color = color;
    }

    public void setWaypoint(LCWaypoint waypoint) {
        this.waypoint = waypoint;
    }

    public void setHologram(Hologram hologram) {
        this.hologram = hologram;
    }

    public void setHoloLocation(Location holoLocation) {
        this.holoLocation = holoLocation;
    }

    public void setLines(TextLine[] lines) {
        this.lines = lines;
    }

    public void setLastBreaker(FPlayer lastBreaker) {
        this.lastBreaker = lastBreaker;
    }

    public void setToBreak(Block toBreak) {
        this.toBreak = toBreak;
    }

    public void setLastBreak(long lastBreak) {
        this.lastBreak = lastBreak;
    }

    public void setCooldown(Cooldown cooldown) {
        this.cooldown = cooldown;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    private static final List<Integer> DESTROY_THRESHOLDS = ImmutableList.of(400, 350, 300, 250, 200, 150, 100, 75, 50, 25);

    public String getName() {
        return this.name;
    }

    public AtomicInteger getTimesToMine() {
        return this.timesToMine;
    }

    public float getLastMessage() {
        return this.lastMessage;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public LCWaypoint getWaypoint() {
        return this.waypoint;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public Location getHoloLocation() {
        return this.holoLocation;
    }

    public TextLine[] getLines() {
        return this.lines;
    }

    public FPlayer getLastBreaker() {
        return this.lastBreaker;
    }

    public Block getToBreak() {
        return this.toBreak;
    }

    public long getLastBreak() {
        return this.lastBreak;
    }

    public Cooldown getCooldown() {
        return this.cooldown;
    }

    public int getTaskId() {
        return this.taskId;
    }

    public DestroyTheCore(String name, ChatColor color) {
        this.name = name;
        this.color = color;
        this.timesToMine = new AtomicInteger();
        this.timesToMine.set(500);
        this.lines = new TextLine[6];
        if (this.holoLocation != null)
            this.waypoint = new LCWaypoint("{0} DTC", this.holoLocation, ColorUtils.toColor(color).asRGB(), true, true);
    }

    public void start() {
        DTCFeature dtcFeature = FeatureManager.getInstance().getByClass(DTCFeature.class);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(dtcFeature.prefix("The {0} DTC &7has begun at ({1}, {2})!", getDisplayName(), this.holoLocation.getBlockX(), this.holoLocation.getBlockZ()));
        Bukkit.broadcastMessage(" ");
        LCPacketNotification lcNotification = new LCPacketNotification("The " + getDisplayName() + " DTC has started.", Duration.ofSeconds(5L).toMillis(), "Info");
        if (this.waypoint != null)
            Bukkit.getOnlinePlayers().forEach(player -> {
                LunarClientAPI.getInstance().sendWaypoint(player, this.waypoint);
                LunarClientAPI.getInstance().sendPacket(player, lcNotification);
            });
        this.taskId = RunnableBuilder.bind(new DTCRehealTask(this)).runAsyncTimer(0L, 20L);
        this.toBreak.setMetadata("activeDTC", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public Faction getLastFaction() {
        return (this.lastBreaker != null) ? this.lastBreaker.getFaction() : null;
    }

    public void end() {
        DTCFeature dtcFeature = FeatureManager.getInstance().getByClass(DTCFeature.class);
        if (this.hologram != null && !this.hologram.isDeleted())
            this.hologram.delete();
        Bukkit.getScheduler().cancelTask(this.taskId);
        Faction capper = getLastFaction();
        if (this.timesToMine.get() == 0 && capper != null) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                FPlayer otherFPlayer = FPlayers.getInstance().getByPlayer(other);
                other.sendMessage(" ");
                other.sendMessage(dtcFeature.prefix("{0} &7have broken the {1} DTC&7!", capper.getTag(otherFPlayer), getDisplayName()));
                other.sendMessage(" ");
            }

            LootBag bag = LootBagPlugin.getInstance().getManager().findLootBag("COMPETITIVE");
            ItemStack lootbag = bag.getLootBag();
            lootbag.setAmount(RandomUtil.getRandInt(1, 3));
            RunnableBuilder.bind(() -> PlayerUtils.giveOrDropProtectedItem(getLastBreaker().getPlayer(), lootbag, 30)).runSync();
        }
        if (this.waypoint != null)
            Bukkit.getOnlinePlayers().forEach(player -> LunarClientAPI.getInstance().removeWaypoint(player, this.waypoint));
        this.toBreak.removeMetadata("activeDTC", FeaturesPlugin.getInstance());
        dtcFeature.setNextCore(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L));
    }

    public void handleMine(Player player) {
        DTCFeature dtcFeature = FeatureManager.getInstance().getByClass(DTCFeature.class);
        this.lastBreak = System.currentTimeMillis();
        this.lastBreaker = FPlayers.getInstance().getByPlayer(player);

        int deltaToAdd = -1;

        if(ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player) instanceof KothSet) {
            deltaToAdd = -2;
        }

        player.sendMessage(dtcFeature.prefix("&7This cores durability is now {0}.", getTimesToMine().getAndAdd(deltaToAdd)));

        if (getTimesToMine().get() == 0) {
            end();
        }
    }

    public void updateHologram() {
        if (this.holoLocation == null)
            return;
        if (this.holoLocation.getWorld() == null)
            return;
        if (this.hologram == null || this.hologram.isDeleted()) {
            RunnableBuilder.bind(() -> {
                this.hologram = HologramsAPI.createHologram(FeaturesPlugin.getInstance(), this.holoLocation);
                IntStream.range(0, this.lines.length).forEach(i ->
                        this.lines[i] = this.hologram.appendTextLine(" "));
            }).runSync();
            return;
        }
        Faction faction = getLastFaction();
        this.lines[0].setText(StringUtil.colorFormat("{0} &7&lDTC", getDisplayName()));
        this.lines[1].setText(StringUtil.colorFormat("&8&m------------------------------"));
        this.lines[2].setText(StringUtil.colorFormat("&7Last Faction: &a{0}", (faction == null) ? "None" : faction.getTag()));
        this.lines[3].setText(StringUtil.colorFormat("&7Durability: &a{0}&7/&c{1}", getTimesToMine().get(), 500));
        this.lines[4].setText(StringUtil.colorFormat("&7[" + ProgressBarUtils.getProgressBar(getTimesToMine().get(), 500, 24, "■", ChatColor.GREEN, ChatColor.RED) + "&7]"));
        this.lines[5].setText(StringUtil.colorFormat("&8&m-------------------------------"));
        updateBlockDamage(this.timesToMine.get());
    }

    public void reheal() {
        if (System.currentTimeMillis() - this.lastBreak >= 60000L && getTimesToMine().get() < 500) {
            DTCFeature dtcFeature = FeatureManager.getInstance().getByClass(DTCFeature.class);
            getTimesToMine().getAndAdd(1);
            if ((float) System.currentTimeMillis() - this.lastMessage >= 15000.0F) {
                Bukkit.broadcastMessage(" ");
                Bukkit.broadcastMessage(dtcFeature.prefix("The {0} DTC &7has started regenerating. Mine it to stop the process!", getDisplayName()));
                Bukkit.broadcastMessage(" ");
                this.lastMessage = (float) System.currentTimeMillis();
            }
        }
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + this.name.replace('_', ' ');
    }

    private void updateBlockDamage(int healthLeft) {
        int destroyStage = DESTROY_THRESHOLDS.indexOf(healthLeft);
        if (destroyStage == -1)
            return;
        AtomicInteger count = new AtomicInteger();
        int dimension = (((CraftWorld) this.holoLocation.getWorld()).getHandle()).dimension;
        DedicatedPlayerList playerList = ((CraftServer) Bukkit.getServer()).getHandle();
        PacketPlayOutBlockBreakAnimation packet = new PacketPlayOutBlockBreakAnimation(count.getAndIncrement(), new BlockPosition(this.toBreak.getX(), this.toBreak.getY(), this.toBreak.getZ()), destroyStage);
        playerList.sendPacketNearby(this.toBreak.getX(), this.toBreak.getY(), this.toBreak.getZ(), 60.0D, dimension, packet);
    }

    public DestroyTheCore setHologramLocation(Location location) {
        if (location == null)
            return this;
        this.holoLocation = location;
        return this;
    }

    public DestroyTheCore setBlockToMine(Block block) {
        if (block == null)
            return this;
        this.toBreak = block;
        return this;
    }
}


