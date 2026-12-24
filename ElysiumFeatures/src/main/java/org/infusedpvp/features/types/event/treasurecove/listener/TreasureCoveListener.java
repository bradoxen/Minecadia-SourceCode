package org.infusedpvp.features.types.event.treasurecove.listener;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveFeature;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveManager;
import org.infusedpvp.features.types.event.treasurecove.data.ChestStatus;
import org.infusedpvp.features.types.event.treasurecove.data.TreasureChest;
import org.infusedpvp.lootbags.utils.DropUtils;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;

public class TreasureCoveListener implements Listener {
    private final TreasureCoveManager treasureCoveManager;

    private final TreasureCoveFeature treasureCoveFeature;

    public TreasureCoveListener(TreasureCoveManager treasureCoveManager, TreasureCoveFeature treasureCoveFeature) {
        this.treasureCoveManager = treasureCoveManager;
        this.treasureCoveFeature = treasureCoveFeature;
    }

    @EventHandler
    public void onChestOpen(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getClickedBlock() == null || event.getClickedBlock().getType() == null)
            return;
        if (!this.treasureCoveManager.isChest(event.getClickedBlock()))
            return;
        event.setCancelled(true);
        if (!this.treasureCoveManager.isRunning()) {
            player.sendMessage(this.treasureCoveFeature.prefix("&cThe treasure cove is currently not running, come back soon!"));
            return;
        }
        String uuid = event.getClickedBlock().getMetadata("treasureChest").get(0).asString();
        UUID u = UUID.fromString(uuid);
        TreasureChest treasureChest = this.treasureCoveManager.getChestByUUID(u);
        if (treasureChest == null) {
            player.sendMessage(this.treasureCoveFeature.prefix("&cThis is meant to be a treasure chest, please report to an admin!"));
            return;
        }
        if (treasureChest.isClaimed()) {
            player.sendMessage(this.treasureCoveFeature.prefix("&cThis treasure chest has already been claimed!"));
            return;
        }
        treasureChest.setClaimed(true);
        treasureChest.setChestStatus(ChestStatus.CLAIMED);
        treasureChest.getSecondLine().setText(StringUtil.color("&d&l • &fStatus: " + treasureChest.getChestStatus().getDisplayName()));
        for (int i = 0; i < 3; i++) {
            Reward reward = RewardUtils.getRandomReward(this.treasureCoveFeature.getRewards().getRewards());
            DropUtils.giveOrDropProtectedItem(player, reward.getItemStack());
        }
        player.sendMessage(this.treasureCoveFeature.prefix("You have received 3 random treasures!"));
        this.treasureCoveManager.getClaimedChests().add(treasureChest);
        if (this.treasureCoveManager.getClaimedChests().size() == this.treasureCoveManager.getTreasureChests().size())
            this.treasureCoveManager.endTreasureCove();
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack itemStack = event.getItemInHand();
        if (itemStack == null || itemStack.getType() == Material.AIR)
            return;
        NBTItem nbtItem = new NBTItem(itemStack);
        if (!nbtItem.hasKey("treasureCove"))
            return;
        if (!event.getPlayer().isOp())
            return;
        TreasureChest treasureChest = new TreasureChest(event.getBlockPlaced().getLocation());
        event.getBlockPlaced().setMetadata("treasureChest", new FixedMetadataValue(FeaturesPlugin.getInstance(), treasureChest.getUuid()));
        this.treasureCoveManager.getTreasureCoveFile().addLocation(event.getBlockPlaced().getLocation());
        event.getPlayer().sendMessage(this.treasureCoveFeature.prefix("You have added a new location!"));
    }
}


