package org.infusedpvp.features.types.event.koth.warp;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import java.beans.ConstructorProperties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.koth.KothFeature;
import org.jetbrains.annotations.NotNull;

public class WarpKothListener implements Listener {
    @ConstructorProperties({"warpKoth", "kothSystem"})
    public WarpKothListener(WarpKoth warpKoth, KothFeature kothSystem) {
        this.warpKoth = warpKoth;
        this.kothSystem = kothSystem;
    }

    public static final LoadingCache<UUID, WarpData> dataCache = CacheBuilder.newBuilder()
            .expireAfterWrite(180L, TimeUnit.MINUTES)
            .build(new CacheLoader<UUID, WarpData>() {
                public WarpKothListener.WarpData load(@NotNull UUID uuid) {
                    return new WarpKothListener.WarpData();
                }
            });

    private final WarpKoth warpKoth;

    private final KothFeature kothSystem;

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage().toLowerCase();
        if (!message.startsWith("/warp koth"))
            return;

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (this.warpKoth.isRunning()) {
            WarpData warpData = dataCache.getUnchecked(player.getUniqueId());
            showMenu(player, warpData);
        } else {
            player.sendMessage(this.kothSystem.prefix("&cThe {0} KOTH &cis currently not running. Please wait until it starts.", this.warpKoth.getDisplayName()));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onTeleport(PlayerTeleportEvent event) {
        Location to = event.getTo();
        if (!to.getWorld().getName().equals(this.warpKoth.getWorldName()))
            return;
        if (to.getWorld() == event.getFrom().getWorld())
            return;
        Player player = event.getPlayer();
        WarpData warpData = dataCache.getIfPresent(player.getUniqueId());
        if (warpData != null && warpData.isDeathbanned() && !player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(this.kothSystem.prefix("&cYou are currently death-banned from this KOTH until the next one begins."));
            return;
        }
        if (player.hasMetadata("warpKoth")) {
            player.removeMetadata("warpKoth", FeaturesPlugin.getInstance());
            dataCache.refresh(player.getUniqueId());
        } else if (!player.hasPermission("essentials.tpo")) {
            event.setCancelled(true);
            player.sendMessage(this.kothSystem.prefix("&cYou cannot teleport to this KOTH without using the /warp koth menu."));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!player.getWorld().getName().equals(this.warpKoth.getWorldName()))
            return;
        event.setKeepInventory(true);
        WarpData warpData = dataCache.getIfPresent(player.getUniqueId());
        if (warpData != null) {
            warpData.deaths++;
            player.sendMessage(this.kothSystem.prefix("&cYou have died at the {0} KOTH&c. You are now &c&lDEATHBANNED &cand can no longer teleport to this KOTH until it runs again.", this.warpKoth.getDisplayName()));
        }
    }

    private void showMenu(Player player, WarpData warpData) {
        Menu menu = new ChestMenu("Warp Koth", 1);
        menu.setButton(4, new Button(() -> {
            ItemBuilder builder = new ItemBuilder(Material.ENDER_PEARL);
            if (this.warpKoth.isRunning()) {
                builder.name((warpData.isDeathbanned() ? "&c&l&m" : "&a&l&n") + "AVAILABLE")
                        .lore("&fThis KOTH will run once a day.", "&fYou will be given &n1 &rlife.", "&fKeep inventory is on, if you die", "&fyou will be death-banned until the", "&fnext KOTH.", " ", ChatColor.DARK_AQUA + "Current Info:", "&fStatus: &aRunning",

                                String.format("&fPercentage: %.2f", this.warpKoth.getPercentage().get()) + "%", "&fProgress: &7[" +
                                        StringUtil.getProgressBar(Math.min(this.warpKoth.getPercentage().intValue(), 100), 100, 20) + "&7]", " ");
                if (warpData.isDeathbanned()) {
                    builder.lore("&7You are &c&lDEATHBANNED&7!", "&7You cannot teleport here!");
                } else {
                    builder.lore("&7You have &f&n" + (1 - warpData
                            .deaths) + "&r life left&7!", "&7Be careful when you teleport!");
                }
            } else {
                builder.name("&c&l&mAVAILABLE")
                        .lore("&fThis KOTH will run once a day.", "&fYou will be given &m1&rlife.", "&fKeep inventory is on, if you die", "&fyou will be death-banned until the", "&fnext KOTH.", " ", ChatColor.DARK_AQUA + "Current Info:", "&fStatus: &cClosed", "&fPercentage: 0.00%", "&fProgress: &7[" +

                                StringUtil.getProgressBar(Math.min(this.warpKoth.getPercentage().intValue(), 100), 100, 20) + "&7]", " ", "&7This event is currently closed.");
            }
            return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
        }, (viewer, information) -> {
            if (warpData.isDeathbanned()) {
                player.sendMessage(this.kothSystem.prefix("&cYou are currently death-banned from this KOTH until the next one begins."));
                return;
            }
            
            player.closeInventory();
            player.setMetadata("warpKoth", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            FeaturesPlugin.getInstance().getEssentials().getUser(player).getAsyncTeleport().teleport(Bukkit.getWorld(this.warpKoth.getWorldName()).getSpawnLocation(), null, PlayerTeleportEvent.TeleportCause.PLUGIN, new CompletableFuture());
        }));
        menu.fill(Button.PLACEHOLDER);
        menu.setRefresh(true);
        menu.show(player);
    }

    protected static class WarpData {
        private int deaths;

        private boolean isDeathbanned() {
            return (this.deaths > 0);
        }
    }
}


