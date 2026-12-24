package org.infusedpvp.features.types.staff.listener;

import com.massivecraft.factions.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staff.StaffFeature;
import org.infusedpvp.features.types.staff.manager.StaffManager;

import java.util.UUID;

public class StaffListener implements Listener {
    private final StaffManager staffManager = FeaturesPlugin.getInstance().getFeatureManager().getByClass(StaffFeature.class).getStaffManager();

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerPvP(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player victim = ((Player) event.getEntity()).getPlayer();
            if (this.staffManager.isInStaffMode(victim))
                event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerHit(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (this.staffManager.isInStaffMode(player))
                event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onHungerLoss(FoodLevelChangeEvent event) {
        if (this.staffManager.isInStaffMode((Player) event.getEntity()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryInteract(InventoryClickEvent event) {
        if (this.staffManager.isInStaffMode((Player) event.getWhoClicked()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onItemPickup(PlayerPickupItemEvent event) {
        if (this.staffManager.isInStaffMode(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (this.staffManager.isInStaffMode(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (this.staffManager.isInStaffMode(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (this.staffManager.isInStaffMode(player))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (this.staffManager.isInStaffMode(player)) {
            this.staffManager.removeStaffMode(player);
        }

        this.staffManager.getVanishedStaff().remove(player.getUniqueId());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        this.staffManager.getVanishedStaff().forEach(uuid -> {
            player.hidePlayer(Bukkit.getPlayer(uuid));
        });
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if(this.staffManager.getStaffChat().contains(player.getUniqueId())) {
            event.setCancelled(true);

            Bukkit.getOnlinePlayers().forEach(lPlayer -> {
                if(lPlayer.hasPermission("infused.staffchat")) {
                    lPlayer.sendMessage(CC.translate("&9[Staff] " + player.getDisplayName() + "&7: &f" + event.getMessage()));
                }
            });
        }
    }
}


