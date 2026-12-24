package org.infusedpvp.factionextras.feature.printer.listener;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.factionextras.feature.printer.event.PlayerPrinterExitEvent;
import org.infusedpvp.factionextras.feature.printer.struct.MaterialInfo;
import org.infusedpvp.factionextras.feature.printer.struct.PlayerPrinterInfo;
import org.infusedpvp.modules.utils.FactionUtils;

public class PrinterListener implements Listener {

    private final PrinterFeature feature;

    public PrinterListener(PrinterFeature feature) {
        this.feature = feature;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!feature.getManager().isInPrinter(event.getPlayer())) {
            return;
        }
        Block block = event.getBlock();
        if (event.getBlock().getType().equals(Material.BED_BLOCK) || event.getBlock().getType().equals(Material.CHEST)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(feature.prefix("&CYou cannot break this block."));
        }


    }

    @EventHandler(ignoreCancelled = true)
    public void onPrinterPlace(BlockPlaceEvent e) {
        Player player = e.getPlayer();
        if (feature.getManager().isInPrinter(player)) {
            ItemStack stack = new ItemStack(e.getItemInHand().getType(), 1, player.getItemInHand().getDurability());
            if (feature.getManager().checkBlacklist(stack.getType())) {
                e.setCancelled(true);
                player.sendMessage(feature.prefix("&cYou cannot use this item while in printer."));
                return;
            }
            PlayerPrinterInfo playerPrinterInfo = feature.getManager().getInfo().get(player.getUniqueId());
            if (!LocUtil.canBreak(player, e.getBlockPlaced().getLocation()))
                return;
            if (!playerPrinterInfo.placeBlock(e.getBlockPlaced(), stack, feature.getManager().getOverride().getOrDefault(new MaterialInfo((byte) stack.getDurability(), stack.getType()), -1.0D)))
                e.setCancelled(true);
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent e) {
        if (!(e.getEntity() instanceof Player))
            return;
        if (feature.getManager().isInPrinter((Player) e.getEntity())) {
            Player player = (Player) e.getEntity();
            player.setFoodLevel(20);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (feature.getManager().isInPrinter(e.getEntity())) {
            e.getEntity().getInventory().clear();
            feature.getManager().printerDisable(e.getEntity());
        }
    }

    @EventHandler
    public void blockBreak(BlockBreakEvent e) {
        Player player = e.getPlayer();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (feature.getManager().checkBlacklist(e.getBlock().getType())) {
            e.setCancelled(true);
            player.sendMessage(feature.prefix("&cYou cannot break this block while in printer."));
            return;
        }
        PlayerPrinterInfo playerPrinterInfo = feature.getManager().getInfo().get(player.getUniqueId());
        playerPrinterInfo.getPlacedBlocks().remove(e.getBlock().getLocation());
    }

    @EventHandler
    public void onPrinterDeny(PlayerDropItemEvent e) {
        Player player = e.getPlayer();
        if (feature.getManager().getNoDrops().contains(player.getUniqueId())) {
            e.setCancelled(true);
            return;
        }
        if (!feature.getManager().isInPrinter(player))
            return;
        e.setCancelled(true);
        if (e.getItemDrop().getItemStack().hasItemMeta() && e.getItemDrop().getItemStack() != null)
            e.getItemDrop().setItemStack(null);
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent e) {
        if (feature.getManager().isInPrinter(e.getPlayer()))
            e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player)
            if (feature.getManager().isInPrinter((Player) e.getDamager())) {
                e.setCancelled(true);
            } else if (e.getEntity() instanceof Player && feature.getManager().isInPrinter((Player) e.getEntity())) {
                if (e.isCancelled() && ((Player) e.getEntity()).getGameMode() != GameMode.CREATIVE)
                    return;
                feature.getManager().printerDisable((Player) e.getEntity());
            }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(PlayerInteractAtEntityEvent e) {
        if (e.getRightClicked() instanceof Player) {
            if (!FactionUtils.isAtleastTruce(e.getPlayer(), (Player) e.getRightClicked()))
                return;
            if (feature.getManager().isInPrinter((Player) e.getRightClicked())) {
                if (e.isCancelled() && ((Player) e.getRightClicked()).getGameMode() != GameMode.CREATIVE)
                    return;
                feature.getManager().printerDisable((Player) e.getRightClicked());
            }
        } else if (feature.getManager().isInPrinter(e.getPlayer())) {
            if (e.isCancelled())
                return;
            e.setCancelled(true);
            e.getPlayer().sendMessage(feature.prefix("&cYou may not do this."));
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player))
            return;
        if (feature.getManager().isInPrinter((Player) e.getEntity()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPrinterChestOpen(PlayerInteractEvent e) {
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = e.getPlayer();
            if (!feature.getManager().isInPrinter(player))
                return;
            if (e.getClickedBlock().getType().equals(Material.DRAGON_EGG) || e.getClickedBlock().getType().equals(Material.CAULDRON) || e.getClickedBlock().getType().equals(Material.FLOWER_POT)) {
                e.setCancelled(true);
            } else {
                if (player.getItemInHand() == null)
                    return;
                if (player.getItemInHand().getType().toString().contains("MONSTER_EGG") || player.getItemInHand().getType().toString().contains("SPAWN_EGG"))
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent e) {
        if (e.getRemover() instanceof Player && feature.getManager().isInPrinter((Player) e.getRemover()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent e) {
        if (feature.getManager().isInPrinter(e.getPlayer()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketFillEvent e) {
        if (feature.getManager().isInPrinter(e.getPlayer()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onHangingPlace(HangingPlaceEvent e) {
        if (feature.getManager().isInPrinter(e.getPlayer()))
            e.setCancelled(true);
    }

    @EventHandler
    public void invOpen(InventoryOpenEvent e) {
        if (e.getPlayer() instanceof Player) {
            Player player = (Player) e.getPlayer();
            if (!feature.getManager().isInPrinter(player))
                return;
            if (!e.getInventory().getType().equals(InventoryType.PLAYER) || !e.getInventory().getType().equals(InventoryType.CREATIVE)) {
                e.setCancelled(true);
                player.sendMessage(feature.prefix("&cYou may not open other inventories while in printer."));
            }
        }
    }

    @EventHandler
    public void onProjectile(ProjectileLaunchEvent e) {
        if (e.getEntity().getShooter() instanceof Player) {
            Player player = (Player) e.getEntity().getShooter();
            if (!feature.getManager().isInPrinter(player))
                return;
            e.setCancelled(true);
            player.sendMessage(feature.prefix("&cYou may not do this."));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPrinterCommand(PlayerCommandPreprocessEvent e) {
        if (!feature.getManager().isInPrinter(e.getPlayer()))
            return;
        Player player = e.getPlayer();
        if (e.getMessage().toLowerCase().startsWith("/printer"))
            return;
        String message = e.getMessage().toLowerCase();
        if (!feature.getFile().getConfig().getBoolean("feature.commands.block-all-commands-except-whitelisted")) {
            for (String string : feature.getFile().getConfig().getStringList("feature.commands.blacklisted-commands")) {
                if (string.equals("*")) {
                    player.sendMessage(feature.prefix("&cYou cannot use that command whilst in printer."));
                    e.setCancelled(true);
                    return;
                }
                if (string.endsWith("*")) {
                    if (message.startsWith("/" + string.split("\\*")[0]) || message.equalsIgnoreCase("/" + string.split(" \\*")[0])) {
                        player.sendMessage(feature.prefix("&cYou cannot use that command whilst in printer."));
                        e.setCancelled(true);
                        return;
                    }
                    continue;
                }
                if (message.equalsIgnoreCase("/" + string)) {
                    player.sendMessage(feature.prefix("&cYou cannot use that command whilst in printer."));
                    e.setCancelled(true);
                    return;
                }
            }
            return;
        }
        for (String string : feature.getFile().getConfig().getStringList("feature.commands.whitelisted-commands")) {
            if (string.equals("*"))
                return;
            if (string.endsWith("*")) {
                if (message.startsWith("/" + string.split("\\*")[0]) || message.equalsIgnoreCase("/" + string.split(" \\*")[0]))
                    return;
                continue;
            }
            if (message.equalsIgnoreCase("/" + string))
                return;
        }
        player.sendMessage(feature.prefix("&cYou cannot use that command whilst in printer."));
        e.setCancelled(true);
    }

    @EventHandler
    public void onPlayerPick(PlayerPickupItemEvent e) {
        Player player = e.getPlayer();
        if (feature.getManager().isInPrinter(player))
            e.setCancelled(true);
    }

    @EventHandler
    public void onLogout(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        if (feature.getManager().isInPrinter(player))
            feature.getManager().printerDisable(player);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player))
            return;
        Player player = (Player) e.getWhoClicked();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (e.getCurrentItem() != null && e.getCurrentItem().hasItemMeta() && !e.getCursor().getType().toString().contains("BANNER"))
            e.getCurrentItem().setItemMeta(null);
        if (e.getCursor() != null && e.getCursor().hasItemMeta() && !e.getCursor().getType().toString().contains("BANNER"))
            e.getCursor().setItemMeta(null);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        Player player = e.getPlayer();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (e.getTo().getChunk() != e.getFrom().getChunk() && !feature.getManager().canUsePrinterThere(player, e.getTo()) && feature.getManager().printerDisable(player, e.getTo(), PlayerPrinterExitEvent.ExitReason.ILLEGAL_ACTION))
            player.sendMessage(feature.prefix("&cYour printer has been disabled for exiting your claim."));
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent e) {
        Player player = e.getPlayer();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (feature.getManager().printerDisable(player))
            player.sendMessage(feature.prefix("&cYou may not teleport whilst in printer."));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInt(PlayerInteractEvent e) {
        Player player = e.getPlayer();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (player.getItemInHand() == null || player.getItemInHand().getType().equals(Material.AIR))
            return;
        if (player.getItemInHand().getType() == Material.ARMOR_STAND || player.getItemInHand().getType().toString().contains("MINECART") || player.getItemInHand().getType().toString().contains("BOAT") || player.getItemInHand().getType() == Material.ITEM_FRAME) {
            e.setCancelled(true);
            player.sendMessage(feature.prefix("&cYou may not use this whilst in printer."));
            player.setItemInHand(new ItemStack(Material.AIR));
            return;
        }
        if ((player.getItemInHand().hasItemMeta() && !player.getItemInHand().getType().toString().contains("BANNER")) || player.getItemInHand().getType().equals(Material.POTION) || player.getItemInHand().getType().toString().contains("MONSTER_EGG") || player.getItemInHand().getType().toString().contains("SPAWN_EGG")) {
            e.setCancelled(true);
            player.sendMessage(feature.prefix("&cYou may not use this whilst in printer."));
            player.setItemInHand(new ItemStack(Material.AIR));
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent e) {
        Player player = e.getPlayer();
        if (!feature.getManager().isInPrinter(player))
            return;
        if (player.getInventory().getItem(e.getNewSlot()) == null || player.getInventory().getItem(e.getNewSlot()).getType() == Material.AIR)
            return;
        if ((player.getInventory().getItem(e.getNewSlot()).hasItemMeta() && !player.getInventory().getItem(e.getNewSlot()).getType().toString().contains("BANNER")) || player.getInventory().getItem(e.getNewSlot()).getType().equals(Material.POTION) || player.getItemInHand().getType().toString().contains("MONSTER_EGG") || player.getItemInHand().getType().toString().contains("SPAWN_EGG")) {
            player.getInventory().setItem(e.getNewSlot(), new ItemStack(Material.AIR));
        }
    }
}
