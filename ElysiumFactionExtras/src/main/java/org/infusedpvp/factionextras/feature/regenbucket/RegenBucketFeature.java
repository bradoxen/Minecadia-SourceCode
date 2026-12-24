package org.infusedpvp.factionextras.feature.regenbucket;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.Faction;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.nbt.NBTEditor;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.features.Feature;

import java.util.UUID;

public class RegenBucketFeature extends Feature {

    @Getter
    private final String itemDisplay;
    private final ItemStack regenBucket;

    @Getter
    private final int placeCost;

    public RegenBucketFeature() {
        super("Regen Buckets", "&9&lRegen Blocks &8➼ &7");

        this.placeCost = 10000;
        this.itemDisplay = StringUtil.color("&8» &6&lRegen Block &8«");
        this.regenBucket = createRegenBucket();
    }

    @Override
    public void onEnable() {
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new RegenBucketCommand(this));
        registerListener(new RegenBucketListener(this));
    }

    private ItemStack createRegenBucket() {
        return new ItemBuilder(Material.STONE)
                .amount(1)
                .name(itemDisplay)
                .lore(" ", "&fThis bucket places &cLava", "&fsources from top to bottom.", "&fPrice per placement: &a" + StringUtil.formatMoney(placeCost), " ", "&c&lNOTE", "&7These can only be used inside", "&7of your own territory.", " ");
    }

    public ItemStack getRegenBucket() {
        return NBTEditor.set(regenBucket.clone(), UUID.randomUUID().toString(), "randomId");
    }

    public boolean isRegenBucket(ItemStack itemStack) {
        return itemStack.getType() == Material.STONE && itemStack.hasItemMeta() &&
                itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(itemDisplay) &&
                itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(0).equals(" "));
    }

    public void verticalTask(FPlayer fPlayer, Material material, Location location) {


        Location currentLoc = location.clone();
        Block block = currentLoc.getBlock();
        do {
            block.setTypeIdAndData(Material.STATIONARY_LAVA.getId(), (byte) 0, false);

            block = currentLoc.add(0, -1, 0).getBlock();
        } while((block.getType() == Material.AIR || block.getType().name().contains("LAVA")) && isValidLocation(fPlayer, currentLoc));

        RunnableBuilder.bind(() -> {
            location.getBlock().setType(Material.LAVA);
            location.getBlock().getState().update(true, true);
        }).runSyncLater(20L);
    }

    private boolean isValidLocation(FPlayer fPlayer, Location changingLoc) {
        Faction faction = Board.getInstance().getFactionAt(new FLocation(changingLoc));
        return faction.getTag().equals(fPlayer.getFaction().getTag());
    }

}
