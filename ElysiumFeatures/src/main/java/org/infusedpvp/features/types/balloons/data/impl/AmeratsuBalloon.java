package org.infusedpvp.features.types.balloons.data.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.util.ParticleEffect;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.utils.LastHitCache;

public class AmeratsuBalloon extends Balloon {
    public static List<Location> getWebs() {
        return webs;
    }

    private static final List<Location> webs = new ArrayList<>();

    private final ParticleEffect.ParticleColor particleColor = new ParticleEffect.OrdinaryColor(0, 0, 0);

    public AmeratsuBalloon() {
        super("Ameratsu", ChatColor.GOLD);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Deal an extra 7.5% damage to all enemies.", "Enjoy a 5% damage reduction from all enemies when in Inferno.", "&6Ameratsu Ability &7&o(Shift Right-Click)");
    }

    public String getLore() {
        return "Goddess of the Sun, whose radiant light banishes shadows and warms hearts.";
    }

    public ItemStack getDisplayItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmFiZWMyNDBhNGNiNTFjYWRjMTg1YTY2MDcyYTJhZWQ3ZjU2MTEyNjk2ZjI0NjU3M2E1MmVlN2RmNGMzMiJ9fX0=");
    }

    public String getDisplayName() {
        return "&6&lAmeratsu &7Balloon";
    }

    public void procAbility(Player user) {
        sendMessage(user, "Ameratsu");

        ArcadeFeature arcadeFeature = FeaturesPlugin.getInstance().getFeatureManager().getByClass(ArcadeFeature.class);
        MatchInfo matchInfo = arcadeFeature.getManager().getPlayerMatch(user);
        Player target = Bukkit.getPlayer(FeaturesPlugin.getInstance().getLastHitCache().getLastHitPlayer(user.getUniqueId()));

        /* logic introduced to only trap the player that you are in an arcade match with */
        if(matchInfo != null) {
            trapPlayer(target);
            return;
        }

        /* otherwise trap every player within x blocks */
        user.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(user, player)).forEach(this::trapPlayer);
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(user);
        if (armorSet == null)
            return;
        if (!armorSet.getInternalName().equalsIgnoreCase("Inferno"))
            return;
        event.setDamage(event.getDamage() * 0.95D);
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.075D);
    }

    public void trapPlayer(final Player player) {
        final Location location = player.getLocation().add(0.0D, 0.5D, 0.0D);
        location.setX(location.getBlockX() + 0.5D);
        location.setZ(location.getBlockZ() + 0.5D);
        if (location.getBlock().getType() == Material.AIR) {
            location.getBlock().setType(Material.WEB);
            webs.add(location.getBlock().getLocation());
            player.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
            int radius = 2;
            final Location cornerOne = new Location(location.getWorld(), location.getX() - radius, location.getY() - radius, location.getZ() - radius);
            final Location cornerTwo = new Location(location.getWorld(), location.getX() + radius, location.getY() + radius, location.getZ() + radius);
            new BukkitRunnable() {
                private int ticks;

                public void run() {
                    if (this.ticks++ < 6 && !player.isDead() && player.isValid() && player.getWorld().equals(location.getWorld()) && LocUtil.canPvp(player, player.getLocation())) {
                        List<Vector> vectors = AmeratsuBalloon.getHollowCube(cornerOne, cornerTwo);
                        for (Vector vector : vectors)
                            ParticleEffect.SPELL_MOB.display(AmeratsuBalloon.this.particleColor, vector.toLocation(location.getWorld()), 50.0D);
                        RunnableBuilder.bind(() -> player.damage(8.0D)).runSync();
                    } else {
                        RunnableBuilder.forPlugin(ArmorSetPlugin.getInstance()).with(() -> location.getBlock().setType(Material.AIR)).runSync();
                        cancel();
                    }
                }
            }.runTaskTimerAsynchronously(ArmorSetPlugin.getInstance(), 0L, 20L);
        }
    }

    public static List<Vector> getHollowCube(Location corner1, Location corner2) {
        List<Vector> result = new ArrayList<>();
        int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
        int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
        int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
        int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
        int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
        int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());
        for (int i = minX; i <= maxX; i++) {
            for (int j = minZ; j <= maxZ; j++) {
                result.add(new Vector(i, minY, j));
                result.add(new Vector(i, maxY, j));
            }
        }
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                result.add(new Vector(x, y, minZ));
                result.add(new Vector(x, y, maxZ));
            }
        }
        for (int z = minZ; z <= maxZ; z++) {
            for (int y = minY; y <= maxY; y++) {
                result.add(new Vector(minX, y, z));
                result.add(new Vector(maxX, y, z));
            }
        }
        return result;
    }
}


