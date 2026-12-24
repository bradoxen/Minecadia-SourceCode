package org.infusedpvp.factionextras.feature.genbucket.listener;

import com.massivecraft.factions.*;
import com.massivecraft.factions.struct.Role;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.genbucket.GenBucketFeature;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenBucketDirection;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenbucketType;
import org.infusedpvp.factionextras.feature.genbucket.task.GenBucketTask;
import org.infusedpvp.modules.utils.FactionUtils;


public class GenbucketListener implements Listener {

    private final GenBucketFeature feature;

    public GenbucketListener(GenBucketFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        feature.getManager().getExplosions().put(event.getBlock().getChunk(), new Cooldown(300L));
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (new NBTItem(event.getItemInHand()).hasKey("genbucket")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onCancelGen(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null) return;

        if (block.getType() != Material.WOOL) return;

        if (!block.hasMetadata("genBlock")) return;

        if(event.getAction().name().contains("RIGHT")) {
            return;
        }

        GenBucketTask task = (GenBucketTask) block.getMetadata("genBlock").get(0).value();

        if (task == null) return;

        Faction faction = FactionUtils.getFactionAt(block.getLocation());

        if (faction == null) return;

        Player player = event.getPlayer();

        FPlayer fPlayer = FactionUtils.getFPlayer(player);
        if (!FactionUtils.isFactionMember(faction, fPlayer))  {
            player.sendMessage(feature.prefix("&cYou must have a faction to cancel this gen."));
            return;
        }

        if (!fPlayer.getRole().isAtLeast(Role.MODERATOR)) {
            player.sendMessage(feature.prefix("&cYou must be atleast a faction mod to cancel this gen."));
            return;
        }

        task.cancelGen(player, feature);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        ItemStack item = event.getItem();
        Player player = event.getPlayer();
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return;
        }

        NBTItem nbt = new NBTItem(item);
        if (!nbt.hasKey("genbucket")) {
            return;
        }

        if(item.isSimilar(feature.getManager().getGenBucketItem(GenbucketType.UNKNOWN))) {
            feature.getManager().getMenu().show(event.getPlayer());
            event.setCancelled(true);
            return;
        }

        player.updateInventory();

        switch (action) {
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
            case RIGHT_CLICK_BLOCK:
            case PHYSICAL:
                event.setCancelled(true);
                GenbucketType type = feature.getManager().fromName(nbt.getString("genbucketType"));
                if (type == null || type == GenbucketType.UNKNOWN) {
                    player.sendMessage(feature.prefix("&cPlease select a genbucket type."));
                    return;
                }

                FPlayer player1 = FPlayers.getInstance().getByPlayer(player);
                if (!player1.hasFaction()) {
                    player.sendMessage(feature.prefix("&cYou must have a faction to use a genbucket."));
                    return;
                }

                if (event.getClickedBlock() == null) {
                    return;
                }

                Cooldown cooldown = feature.getManager().getExplosions().get(event.getClickedBlock().getChunk());
                if (cooldown != null && !cooldown.isOver()) {
                    player.sendMessage(feature.prefix("&cDue to explosions, you may not place genbuckets for another {0}.", cooldown.getFormattedTime()));
                    return;
                }

                FLocation fLocation = new FLocation(event.getClickedBlock().getLocation());
                if (Board.getInstance().getFactionAt(fLocation).isSystemFaction() || Board.getInstance().getFactionAt(fLocation) != player1.getFaction()) {
                    player.sendMessage(feature.prefix("&cYou can only use genbuckets in your own territory."));
                    return;
                }

                if (!player1.getRole().isAtLeast(Role.MODERATOR)) {
                    player.sendMessage(feature.prefix("&cYou must be atleast a faction mod to use a genbucket."));
                    return;
                }

                double balance = CommonsPlugin.getInstance().getEconomy().getBalance(player);
                if (type.getPrice() > balance) {
                    player.sendMessage(feature.prefix("&cYou cannot afford to place this genbucket."));
                    return;
                }

                BlockFace face = event.getBlockFace();
                if (feature.getManager().isHorizontal(type) && !GenBucketDirection.parseFromBlockFace(face).name().contains("H")) {
                    player.sendMessage(feature.prefix("&cYou may not place this genbucket this direction."));
                    return;
                }

                if (!feature.getManager().isHorizontal(type) && GenBucketDirection.parseFromBlockFace(face).name().contains("H")) {
                    Location location = player.getLocation();
                    if(event.getClickedBlock().getLocation().getY() >= location.getY()) {
                        face = BlockFace.DOWN;
                    } else {
                        face = BlockFace.UP;
                    }
                }

                CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, type.getPrice());
                player.sendMessage(feature.prefix("You used a {0} &7genbucket for &a${1}&7.", feature.getManager().getGenbucketMaterialFriendlyName(type), StringUtil.formatMoneySymbol(type.getPrice())));
                new GenBucketTask(player, event.getClickedBlock().getRelative(event.getBlockFace()).getLocation(), type, GenBucketDirection.parseFromBlockFace(face)).runTaskTimer(FactionExtras.getInstance(), 0L, 5L);
            case RIGHT_CLICK_AIR:
            default:
                event.setCancelled(true);
        }
    }
}
