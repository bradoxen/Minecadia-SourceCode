package org.infusedpvp.features.types.itemfilter;

import java.beans.ConstructorProperties;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.features.types.itemfilter.data.ItemFilter;

public class ItemFilterListener implements Listener {
    private final ItemFilterFeature itemFilterFeature;

    private final Map<UUID, Cooldown> messageCooldown;

    @ConstructorProperties({"itemFilterFeature"})
    public ItemFilterListener(ItemFilterFeature itemFilterFeature) {
        this.messageCooldown = new HashMap<>();
        this.itemFilterFeature = itemFilterFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        ItemFilter itemFilter = this.itemFilterFeature.getFilter(player);
        if (itemFilter == null || !itemFilter.isEnabled())
            return;
        ItemStack itemStack = event.getItem().getItemStack();
        if (itemStack != null && !itemFilter.isFiltered(itemStack)) {
            event.setCancelled(true);
            Cooldown cooldown = this.messageCooldown.get(player.getUniqueId());
            if (cooldown == null || cooldown.isOver()) {
                player.sendMessage(this.itemFilterFeature.prefix("&cSome items cannot be looted because your filter is enabled. Use /filter toggle to disable your filter."));
                this.messageCooldown.put(player.getUniqueId(), new Cooldown(60L));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        this.itemFilterFeature.getFilter(event.getPlayer(), true).load();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        this.messageCooldown.remove(event.getPlayer().getUniqueId());
        ItemFilter itemFilter = this.itemFilterFeature.getFilters().remove(event.getPlayer().getUniqueId());
        if (itemFilter != null)
            itemFilter.save();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        this.messageCooldown.remove(event.getPlayer().getUniqueId());
        ItemFilter itemFilter = this.itemFilterFeature.getFilters().remove(event.getPlayer().getUniqueId());
        if (itemFilter != null)
            itemFilter.save();
    }
}


 