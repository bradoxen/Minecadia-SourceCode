package org.infusedpvp.features.types.arcade.listener;

import com.rit.sucy.WorldGuardUtils;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.event.ArcadeJoinEvent;
import org.infusedpvp.features.types.arcade.event.ArcadeLeaveEvent;
import org.infusedpvp.features.types.arcade.event.ArcadeMatchStartEvent;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

@Getter
public class ArcadeHitListener implements Listener {
    private final ArcadeFeature feature;

    public ArcadeHitListener(ArcadeFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof org.bukkit.entity.Projectile && event.getDamager().getWorld().getName().contains("arcade"))
            event.setCancelled(true);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (!(event.getDamager() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        Player damaged = (Player) event.getEntity();

        if (!this.feature.getManager().isInArcade(damaged) || !this.feature.getManager().isInArcade(damager))
            return;

        if (event.isCancelled()) {
            event.setCancelled(true);
            return;
        }

        if (this.feature.getManager().isInDarkZone(damaged) || this.feature.getManager().isInDarkZone(damager))
            return;

        MatchInfo damagedCheck = this.feature.getManager().getPlayerMatch(damaged);

        if (damagedCheck == null) {
            MatchInfo info = this.feature.getManager().getPlayerMatch(damager);
            if (info != null) {
                damager.sendMessage(this.feature.prefix("&cYou are already in an arcade with {0}.", damager.getMetadata("activeArcade").get(0).asString()));
                event.setCancelled(true);
                return;
            }
        }

        if(this.feature.getManager().getAntiClean().contains(damaged.getUniqueId())) {
            damager.sendMessage(this.feature.prefix("&cYou cannot tag that player as they have anti-clean."));
            event.setCancelled(true);
            return;
        }

        if(this.feature.getManager().getAntiClean().contains(damager.getUniqueId())) {
            damager.sendMessage(this.feature.prefix("&cYou cannot tag that player whilst you have anti-clean."));
            event.setCancelled(true);
            return;
        }

        if (damagedCheck != null) {
            String allowedToHit = damaged.getMetadata("activeArcade").get(0).asString();

            if (!damager.getName().equals(allowedToHit)) {
                damager.sendMessage(this.feature.prefix("&cThis player is already in an arcade with {0} and ends in {1}s. ", allowedToHit, damagedCheck.getTimeLeft()));
                event.setCancelled(true);
                return;
            }

            damagedCheck.resetTime();
            return;
        }

        MatchInfo recent = new MatchInfo(damager, damaged);
        this.feature.getManager().getCurrentMatches().add(recent);

        damaged.sendMessage(this.feature.prefix("&c{0} has started an arcade against you.", damager.getName()));
        damager.sendMessage(this.feature.prefix("&cYou have started an arcade against {0}.", damaged.getName()));

        recent.begin();
        ArcadeMatchStartEvent startEvent = new ArcadeMatchStartEvent(recent);
        Bukkit.getPluginManager().callEvent(startEvent);

    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if(this.feature.getManager().getAntiClean().contains(player.getUniqueId())) {
            this.feature.getManager().getAntiClean().remove(player.getUniqueId());
        }

        if (this.feature.getManager().isInArcade(player)) {
            player.sendMessage(this.feature.prefix("&cYou have been sent to spawn for logging out in the arcade."));
            player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        }
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        MatchInfo info = this.feature.getManager().getPlayerMatch(player);

        UUID playerTest;

        if (info != null) {
            if(player.getUniqueId().equals(info.getPlayer1())) {
                playerTest = info.getPlayer2().getUniqueId();
            } else {
                playerTest = info.getPlayer1().getUniqueId();
            }

            this.feature.getManager().getAntiClean().add(playerTest);

            new BukkitRunnable() {
                @Override
                public void run() {
                    feature.getManager().getAntiClean().remove(playerTest);
                }
            }.runTaskLater(FeaturesPlugin.getInstance(), 20 * 15);

            info.reset();
        }
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        MatchInfo info = this.feature.getManager().getPlayerMatch(player);

        if (info != null)
            info.reset();
    }

    @EventHandler
    public void onArcadeJoin(ArcadeJoinEvent event) {
        Player player = event.getPlayer();
        player.sendMessage(this.feature.prefix("You have joined the arcade!"));
    }

    @EventHandler
    public void onArcadeLeave(ArcadeLeaveEvent event) {
        Player player = event.getPlayer();
        player.sendMessage(this.feature.prefix("You have left the Arcade!"));
    }

    @EventHandler
    public void onPotionSplash(PotionSplashEvent event) {
        if (!event.getEntity().getWorld().getName().contains("arcade")) return;
        if (WorldGuardUtils.getRegionsIn(event.getEntity().getLocation()).contains("dark_arcade_region")) return;
        if (!(event.getEntity().getShooter() instanceof Player)) return;

        Player thrower = (Player) event.getEntity().getShooter();
        Collection<LivingEntity> entities = event.getAffectedEntities();
        List<Player> players = entities.stream().filter(entity -> entity instanceof Player).map(Player.class::cast).collect(Collectors.toList());
        MatchInfo info = this.feature.getManager().getPlayerMatch(thrower);

        if (info == null) {
            for (Player player : players) {
                MatchInfo info1 = this.feature.getManager().getPlayerMatch(player);
                if (info1 != null) {
                    event.setIntensity(player, 0.0D);
                }
            }
            return;
        }

        for (Player player : players) {
            if (player != info.getPlayer1() && player != info.getPlayer2()) {
                event.setIntensity(player, 0.0D);
            }
        }
    }

    @EventHandler
    public void onItemPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        if (this.feature.getManager().isInArcade(player) && !this.feature.getManager().isInDarkZone(player)) {
            if (!event.getItem().hasMetadata("droppedBy"))
                return;

            String thrower = event.getItem().getMetadata("droppedBy").get(0).asString();
            MatchInfo info = this.feature.getManager().getPlayerMatch(player);

            if (info == null)
                return;

            if (!(info.getPlayer1().getName().equals(thrower)) && !(info.getPlayer2()).getName().equals(thrower))
                event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        if (this.feature.getManager().isInArcade(event.getPlayer()) && !this.feature.getManager().isInDarkZone(event.getPlayer()))
            event.getItemDrop().setMetadata("droppedBy", new FixedMetadataValue(FeaturesPlugin.getInstance(), event.getPlayer().getName()));
    }
}


