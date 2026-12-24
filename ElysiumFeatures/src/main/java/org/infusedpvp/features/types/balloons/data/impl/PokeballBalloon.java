package org.infusedpvp.features.types.balloons.data.impl;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.inventorypets.PetsPlugin;

public class PokeballBalloon extends Balloon implements Listener {
    public PokeballBalloon() {
        super("Pokeball", ChatColor.RED);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("15% Reduced Pet Cooldown.", "25% Pet Collar Negation.", "&cPoke Capture Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "&fUse your inner Ash to capture your opponents' pets!";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTNlNjg3NjhmNGZhYjgxYzk0ZGY3MzVlMjA1YzNiNDVlYzQ1YTY3YjU1OGYzODg0NDc5YTYyZGQzZjRiZGJmOCJ9fX0=");
    }

    public String getDisplayName() {
        return "&c&lPoke&f&lball &7Balloon";
    }

    public void procAbility(final Player user) {
        sendMessage(user, "Poke Capture");
        final Player target = Bukkit.getPlayer(FeaturesPlugin.getInstance().getLastHitCache().getLastHitPlayer(user.getUniqueId()));
        if (target == null)
            return;
        final ArmorStand stand = user.getWorld().spawn(user.getLocation().clone().add(0.5D, 2.0D, 0.5D), ArmorStand.class);
        stand.setSmall(true);
        stand.setGravity(false);
        stand.setVisible(false);
        stand.setHelmet(new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTNlNjg3NjhmNGZhYjgxYzk0ZGY3MzVlMjA1YzNiNDVlYzQ1YTY3YjU1OGYzODg0NDc5YTYyZGQzZjRiZGJmOCJ9fX0="));
        new BukkitRunnable() {
            private final double teleportDistance = 0.85D;

            public void run() {
                if (target.isDead() || !target.isOnline() || !target.isValid() || target.getWorld() != stand.getWorld()) {
                    stand.remove();
                    cancel();
                    return;
                }
                Location targetLocation = target.getEyeLocation();
                double distance = targetLocation.distance(stand.getLocation());
                if (distance > 25.0D) {
                    stand.remove();
                    cancel();
                    return;
                }
                if (distance <= 0.5D) {
                    if (!LocUtil.canPvp(target, target.getLocation())) {
                        stand.remove();
                        cancel();
                        return;
                    }
                    stand.remove();
                    target.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You have been hit by &f{0}'s& &cPoke&fball&7!", user.getName()));
                    target.playSound(target.getLocation(), Sound.CHICKEN_EGG_POP, 1.0F, 1.5F);
                    target.setMetadata("lockdowned", new FixedMetadataValue(PetsPlugin.getInstance(), true));
                    RunnableBuilder.bind(() -> {
                        target.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You have broke through &f{0}'s& &cPoke&fball&7 and have saved your pets&7!", user.getName()));
                        target.removeMetadata("lockdowned", PetsPlugin.getInstance());
                    }).runSyncLater(300L);
                    cancel();
                    return;
                }
                Location standLocation = stand.getLocation();
                Vector direction = targetLocation.subtract(standLocation).toVector().normalize().multiply(0.85D);
                Location newLocation = standLocation.add(direction);
                stand.teleport(newLocation);
            }
        }.runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 0L, 2L);
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("pokeballBalloon", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("pokeballBalloon", FeaturesPlugin.getInstance());
    }
}


