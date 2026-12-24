package org.infusedpvp.features.types.factions.finspect;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;

import java.beans.ConstructorProperties;
import java.util.List;

import net.coreprotect.CoreProtect;
import net.coreprotect.CoreProtectAPI;
import org.apache.commons.lang.WordUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.FeaturesPlugin;

public class FInspectListener implements Listener {
    private final FInspectFeature fInspectFeature;

    @ConstructorProperties({"fInspectFeature"})
    public FInspectListener(FInspectFeature fInspectFeature) {
        this.fInspectFeature = fInspectFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!event.getMessage().toLowerCase().startsWith("/f inspect"))
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!player.hasMetadata("factionInspect")) {
            FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
            if (!fPlayer.hasFaction()) {
                player.sendMessage(this.fInspectFeature.prefix("&cYou must have a faction to use inspect mode."));
                return;
            }
            player.setMetadata("factionInspect", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
            player.sendMessage(this.fInspectFeature.prefix("You have &aenabled &7inspect mode."));
        } else {
            player.removeMetadata("factionInspect", FeaturesPlugin.getInstance());
            player.sendMessage(this.fInspectFeature.prefix("You have &cdisabled &7inspect mode."));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK)
            return;
        Player player = event.getPlayer();
        if (!this.fInspectFeature.isInspecting(player))
            return;
        event.setCancelled(true);
        Block block = event.getClickedBlock();
        if (!LocUtil.canBreak(player, block.getLocation())) {
            player.sendMessage(this.fInspectFeature.prefix("&cYou can only inspect locations where you have access to build."));
            return;
        }
        RunnableBuilder.bind(() -> {
            List<String[]> blockLookup = CoreProtect.getInstance().getAPI().blockLookup(block, 86400);
            if (blockLookup == null || blockLookup.isEmpty()) {
                player.sendMessage(this.fInspectFeature.prefix("&cThis block has no recent editing history stored."));
                return;
            }
            Location location = block.getLocation();
            player.sendMessage(this.fInspectFeature.prefix(StringUtil.format("&7Inspecting block at &a{0}&7, &a{1}&7, &a{2}&7...", location.getBlockX(), location.getBlockY(), location.getBlockZ())));
            for (String[] data : blockLookup) {
                CoreProtectAPI.ParseResult parseResult = CoreProtect.getInstance().getAPI().parseResult(data);
                if (parseResult.getType() == null)
                    continue;
                player.sendMessage(ChatColor.GOLD + TimeUnits.convertMillisToString(System.currentTimeMillis() - parseResult.getTime() * 1000L) + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + parseResult.getPlayer() + " " + ChatColor.WHITE + parseResult.getActionString().toLowerCase() + " of " + ChatColor.GRAY + WordUtils.capitalizeFully(parseResult.getType().name()).replace("_", " "));
            }
        }).runAsync();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        this.fInspectFeature.disable(player, FInspectFeature.DisableReason.DAMAGE);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(PlayerDeathEvent event) {
        Player player = event.getEntity();
        this.fInspectFeature.disable(player, FInspectFeature.DisableReason.DEATH);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamageEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player))
            return;
        Player player = (Player) event.getDamager();
        this.fInspectFeature.disable(player, FInspectFeature.DisableReason.DEALT_DAMAGE);
    }
}


