package org.infusedpvp.factionextras.feature.regenbucket;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.regenbucket.event.RegenBucketPlaceEvent;

public class RegenBucketListener implements Listener {

    private final RegenBucketFeature regenBucketFeature;

    public RegenBucketListener(RegenBucketFeature regenBucketFeature) {
        this.regenBucketFeature = regenBucketFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBucketEmpty(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();
        if(itemStack == null || !regenBucketFeature.isRegenBucket(itemStack))
            return;

        event.setCancelled(true);

        Block block = event.getBlock().getRelative(event.getBlock().getFace(event.getBlock()));
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if(!fPlayer.hasFaction() || Board.getInstance().getFactionAt(new FLocation(player.getLocation())) != fPlayer.getFaction()) {
            player.sendMessage(regenBucketFeature.prefix("&cYou cannot use a Regen Bucket outside of your Faction territory."));
            return;
        }

        int cost = regenBucketFeature.getPlaceCost();
        if(!CommonsPlugin.getInstance().getEconomy().has(player, cost)) {
            player.sendMessage(regenBucketFeature.prefix(StringUtil.insufficientBalanceMessage(player, cost, "to place this Regen Block")));
            return;
        }

        CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, cost);

        RegenBucketPlaceEvent placeEvent = new RegenBucketPlaceEvent(player);
        placeEvent.call();

        player.sendMessage(regenBucketFeature.prefix("You used a {0} &7for &a{1}&7.", StringUtil.color("&9&lRegen Bucket"), StringUtil.formatMoney(cost)));
        regenBucketFeature.verticalTask(fPlayer, Material.LAVA, block.getLocation());
    }
}
