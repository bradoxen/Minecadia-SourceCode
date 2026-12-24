package org.infusedpvp.features.types.crew.listener;

import java.beans.ConstructorProperties;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class CrewListener implements Listener {
    private final CrewFeature feature;

    @ConstructorProperties({"feature"})
    public CrewListener(CrewFeature feature) {
        this.feature = feature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageWithCrew(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player))
            return;
        if (!(event.getEntity() instanceof Player))
            return;
        if (LocUtil.canPvp((Player) event.getEntity(), event.getEntity().getLocation()))
            return;
        Player player = (Player) event.getDamager();
        if (player.hasMetadata("hybridShard")) {
            this.feature.getManager().getRegistered().forEach(crew -> crew.applyAttackEffects(player, event));
            return;
        }
        Crew crew = this.feature.getManager().getCrewCache(player);
        if (crew == null)
            return;
        crew.applyAttackEffects(player, event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCommandProcess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.isOp())
            return;
        Crew crew = this.feature.getManager().getCrew(player);
        if (crew != null)
            return;
        if (event.getMessage().toLowerCase().startsWith("/choosecrew") || event.getMessage().toLowerCase().startsWith("/choosesector"))
            return;
        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("&cYou cannot execute any commands without first choosing a Sector."));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player.isOp())
            return;
        Crew crew = this.feature.getManager().getCrew(player);
        if (crew != null)
            return;
        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("&cYou cannot send a message without first choosing a crew."));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        Crew crew = this.feature.getManager().getCrew(player);
        if (crew != null)
            return;
        if (player.getWorld().getName().toLowerCase().contains("crew"))
            return;
        player.teleport(Bukkit.getWorld("world_crew").getSpawnLocation(), PlayerTeleportEvent.TeleportCause.PLUGIN);
        Logger.log(player.getName() + " Teleported out of the crew world! (Doesnt have a crew?)");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        RunnableBuilder.bind(() -> {
            if (profile != null) {
                Crew crew = this.feature.getManager().getCrewByName(profile.getSector());
                if (crew == null) {
                    player.setFlying(false);
                    player.setAllowFlight(false);
                    PlayerUtils.playSound(player, Sound.ENDERDRAGON_GROWL, 0.85F);
                    player.sendMessage(" ");
                    player.sendMessage(this.feature.prefix("Welcome to the Crew Hub! You have 4 Crews to choose from where each Sector provides unique abilities which are granted to you as a member of that Sector."));
                    player.sendMessage(this.feature.prefix("Choose carefully, as once you choose a Crew, you can only change Crews with a &d&lCrew Gem&7."));
                    player.sendMessage(" ");
                    player.teleport(Bukkit.getWorld("world_crew").getSpawnLocation(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                }
            }
        }).runSyncLater(5L);
    }
}


