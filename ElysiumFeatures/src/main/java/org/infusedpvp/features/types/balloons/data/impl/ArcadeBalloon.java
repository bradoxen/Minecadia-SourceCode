package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;

public class ArcadeBalloon extends Balloon implements Listener {
    public ArcadeBalloon() {
        super("Arcade", ChatColor.RED);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 5% damage to all enemies in Arcade.", "Enjoy a 5% damage reduction from all enemies in Arcade.", "&cEntry Denial Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fUse this balloon for an arcade showdown, where victory floats just within reach.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDZhMWRjZDJhMjUzOTIxOGEwNGQyYzJjMTIxMTU4YzJlNzcyZDE1YTU5Y2MwMDJkYzllZTZhY2EyZGViNGUwYiJ9fX0=");
    }

    public String getDisplayName() {
        return "&c&lA&e&lr&a&lc&b&la&d&ld&5&le &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Entry Denial");
        Player target = Bukkit.getPlayer(FeaturesPlugin.getInstance().getLastHitCache().getLastHitPlayer(user.getUniqueId()));

        if (target == null)
            return;

        target.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You are now blocked from Safe Zones for &f10 seconds&7!"));
        target.setMetadata("entryDenial", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));

        RunnableBuilder.bind(() -> {
            target.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You are no longer blocked from Safe Zones!"));
            target.removeMetadata("entryDenial", FeaturesPlugin.getInstance());
        }).runSyncLater(200L);
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (user.getWorld().getName().toLowerCase().contains("arcade"))
            event.setDamage(event.getDamage() * 0.95D);
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (user.getWorld().getName().toLowerCase().contains("arcade"))
            event.setDamage(event.getDamage() * 1.05D);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        if (to.getBlockX() == from.getBlockX() && to.getBlockY() == from.getBlockY() && to.getBlockZ() == from.getBlockZ())
            return;
        Player player = event.getPlayer();
        if (!player.hasMetadata("entryDenial"))
            return;
        if (LocUtil.canPvp(player, from) && !LocUtil.canPvp(player, to)) {
            event.setTo(from);
            BalloonFeature balloonFeature = FeatureManager.getInstance().getByClass(BalloonFeature.class);
            player.sendMessage(balloonFeature.prefix("You are currently refrained from entering safezone&7."));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onTeleport(PlayerTeleportEvent event) {
        onMove(event);
    }
}


