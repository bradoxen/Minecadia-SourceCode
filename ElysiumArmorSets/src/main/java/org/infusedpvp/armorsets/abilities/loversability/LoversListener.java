package org.infusedpvp.armorsets.abilities.loversability;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.util.ChanceUtil;


public class LoversListener implements Listener {

    private final ArmorSetPlugin plugin;

    public LoversListener(ArmorSetPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDefense(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if(!plugin.getAbilityManager().getLoversManager().hasLovers(player.getUniqueId())) return;

        if(!ChanceUtil.doChance(plugin.getDefaultConfig().getLoversActivationChance())) return;

        plugin.getAbilityManager().getLoversManager().addLoversHearts(player.getUniqueId());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        LoversManager loversManager = plugin.getAbilityManager().getLoversManager();

        if(!loversManager.hasLovers(event.getPlayer().getUniqueId())) return;

        if(loversManager.hasLoversTask(event.getPlayer().getUniqueId())) return;

        loversManager.removeLovers(event.getPlayer().getUniqueId(), false);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        LoversManager loversManager = plugin.getAbilityManager().getLoversManager();

        if(!loversManager.hasLovers(event.getEntity().getUniqueId())) return;

        loversManager.removeLovers(event.getEntity().getUniqueId(), true);
    }
}
