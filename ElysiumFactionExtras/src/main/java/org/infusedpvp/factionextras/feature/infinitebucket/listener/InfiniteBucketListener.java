package org.infusedpvp.factionextras.feature.infinitebucket.listener;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.Role;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.infinitebucket.InfiniteBucketFeature;
import org.infusedpvp.factionextras.feature.infinitebucket.struct.InfiniteBucketType;

public class InfiniteBucketListener implements Listener {

    private final InfiniteBucketFeature feature;

    public InfiniteBucketListener(InfiniteBucketFeature feature) {
        this.feature = feature;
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
        if (!nbt.hasKey("infinitebucket")) {
            return;
        }
        switch (action) {
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
                feature.getManager().getMenu().show(event.getPlayer());
                event.setCancelled(true);
                return;
            case RIGHT_CLICK_BLOCK:
            case PHYSICAL:
                event.setCancelled(true);
                InfiniteBucketType type = feature.getManager().fromName(nbt.getString("infiniteType"));
                if (type == null || type == InfiniteBucketType.UNKNOWN) {
                    player.sendMessage(feature.prefix("&cPlease select a infinite bucket type."));
                    return;
                }
                FPlayer player1 = FPlayers.getInstance().getByPlayer(player);
                if (!player1.hasFaction()) {
                    player.sendMessage(feature.prefix("&cYou must have a faction to use a infinite bucket."));
                    return;
                }
                if (event.getClickedBlock() == null) {
                    return;
                }
                FLocation fLocation = new FLocation(event.getClickedBlock().getLocation());
                if (Board.getInstance().getFactionAt(fLocation).isSystemFaction() || Board.getInstance().getFactionAt(fLocation) != player1.getFaction()) {
                    player.sendMessage(feature.prefix("&cYou can only use a infinite bucket in your own territory."));
                    return;
                }
                if (!player1.getRole().isAtLeast(Role.MODERATOR)) {
                    player.sendMessage(feature.prefix("&cYou must be atleast a faction mod to use a infinite bucket."));
                    return;
                }
                double balance = CommonsPlugin.getInstance().getEconomy().getBalance(player);
                if (type.getPrice() > balance) {
                    player.sendMessage(feature.prefix("&cYou cannot afford to place this infinite bucket."));
                    return;
                }
                CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, type.getPrice());
                player.sendMessage(feature.prefix("You used a {0} &7infinite bucket for &a${1}&7.", type.getInternalName(), StringUtil.formatMoneySymbol(type.getPrice())));
                Location toPlace = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation();
                toPlace.getBlock().setType(feature.getManager().getInfiniteBucketMaterial(type));
            case RIGHT_CLICK_AIR:
            default:
                event.setCancelled(true);
        }
    }
}