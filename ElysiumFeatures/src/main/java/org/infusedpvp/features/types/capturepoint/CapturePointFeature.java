package org.infusedpvp.features.types.capturepoint;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.LogUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.capturepoint.cachers.CapturePointCacher;
import org.infusedpvp.features.types.capturepoint.commands.CapturePointCommand;
import org.infusedpvp.features.types.capturepoint.enums.CapType;
import org.infusedpvp.features.types.capturepoint.tasks.CapturePointCapTask;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.LootTable;

public class CapturePointFeature extends Feature implements Listener {
    public LootTable lootTable;

    public LootTable getLootTable() {
        return this.lootTable;
    }

    public CapturePointFeature() {
        super("Capture_Point", "&a&lCapture Point &8➼ &7");
    }

    public static boolean isPlayerCapping(Player player) {
        return (CapturePointCacher.getPlayer(player) != null);
    }

    public static boolean isPlayerLMS(Player player) {
        CapturePointCacher top = CapturePointCacher.getLongestPlayerAlive(CapType.NETHER);
        if (top != null && !top.getPlayerName().contentEquals(player.getName()))
            top = CapturePointCacher.getLongestPlayerAlive(CapType.SPAWN);
        return (top != null && top.getPlayerName().contentEquals(player.getName()));
    }

    public void onEnable() {
        LootManagerPlugin.getInstance().getLootTableManager().addTable("Capture_Point", Material.EYE_OF_ENDER);
        this.lootTable = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("Capture_Point");
        new CapturePointCapTask().runTaskTimer(FeaturesPlugin.getInstance(), 20L, 20L);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new CapturePointCommand());
        registerListener(this);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        CapturePointCacher cacher = CapturePointCacher.getPlayer(player);
        if (cacher != null) {
            cacher.remove();
            LogUtil.info("[InfusedFeatures] " + player.getName() + " has been removed from the Capture Point cache!");
        }
    }
}


