package org.infusedpvp.features.types.staff.listener;

import com.google.common.collect.Lists;
import com.massivecraft.factions.util.CC;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staff.StaffFeature;
import org.infusedpvp.features.types.staff.manager.StaffManager;
import org.infusedpvp.modules.utils.fanciful.FancyMessage;

public class FreezeListener implements Listener {
    private final List<String> whitelistedCommands = Lists.newArrayList("msg", "message", "f c p", "f c f", "reply", "r");

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (StaffManager.getInstance().isFrozen(player))
            event.setTo(event.getFrom());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        if (StaffManager.getInstance().isFrozen(player))
            event.setCancelled(true);
    }

    @EventHandler
    public void onAttacked(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (!StaffManager.getInstance().isFrozen(player))
                return;
            if (event.getDamager() instanceof Player)
                event.getDamager().sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cThis player is currently frozen."));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            if (!StaffManager.getInstance().isFrozen(player))
                return;
            player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou cannot attack players whilst frozen."));
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL &&
                StaffManager.getInstance().isFrozen(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (StaffManager.getInstance().isFrozen(event.getPlayer()))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommandProccess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        if (!StaffManager.getInstance().isFrozen(player))
            return;
        if (player.isOp())
            return;
        if (message.startsWith("/" + this.whitelistedCommands))
            return;
        event.setCancelled(true);
        player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou cannot use commands whilst frozen"));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryMove(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!StaffManager.getInstance().isFrozen(player))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (StaffManager.getInstance().isFrozen(player))
            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (staff.hasPermission("infused.staff"))
                    new FancyMessage(StringUtil.color("&c&l[FROZEN] " + player.getDisplayName() + " &chas left the server."))
                            .tooltip(CC.Gray + "Click Here To Ban!").command("/tempban " + player.getName() + " Logged Out Whilst Frozen 3d").send(staff);
            }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (StaffManager.getInstance().isFrozen(player)) {
            event.setCancelled(true);
            player.sendMessage(CC.translate("&c&l[!] &cYour message has been received by staff."));
            player.sendMessage(CC.translate("&7Message: &f" + event.getMessage()));
            sendChatMessage(player, event.getMessage());
        }
    }

    @EventHandler
    public void onPlayerDropItems(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (StaffManager.getInstance().isFrozen(player)) {
            event.setCancelled(true);
            player.sendMessage(CC.translate("&cYou cannot drop items at this moment."));
        }
    }

    public void sendChatMessage(Player player, String string) {
        for (Player all : Bukkit.getOnlinePlayers()) {
            if (!all.hasPermission("infused.staff"))
                continue;
            all.sendMessage(CC.translate("&c&l[FROZEN] " + player.getDisplayName() + "&4: &c" + string));
        }
    }
}


 