package org.infusedpvp.features.commands;

import com.massivecraft.factions.util.CC;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.features.FeatureManager;

public class BlockPrinterCommands implements Listener {

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if(event.getMessage().equals("/printer"))
            return;

        if(FeatureManager.getInstance().getByClass(PrinterFeature.class).getManager().isInPrinter(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(CC.translate("&b&lPrinter &8➼ &7You cannot execute this command inside printer mode."));
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if(event.getBlock().getType() == Material.DIAMOND_BLOCK || event.getBlock().getType() == Material.EMERALD_BLOCK || event.getBlock().getType() == Material.IRON_BLOCK) {
            if(FeatureManager.getInstance().getByClass(PrinterFeature.class).getManager().isInPrinter(event.getPlayer())) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(CC.translate("&b&lPrinter &8➼ &7You cannot place these inside printer mode."));
            }
        }
    }
}
