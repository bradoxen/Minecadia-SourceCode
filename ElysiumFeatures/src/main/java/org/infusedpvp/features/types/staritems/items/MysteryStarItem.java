package org.infusedpvp.features.types.staritems.items;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;
import org.infusedpvp.features.types.partneritems.items.GrapplerItem;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class MysteryStarItem extends ClickItem {
    public String getName() {
        return "mystery_star_item";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.NETHER_STAR).name("&c&lMystery &e&lStar Item").lore(" ", "&fLeft click to view all", "&fpossible star items.", "&fRight click me to receive", "&fa mystery star item.", " ");
    }

    public boolean onClick(Player player, ItemStack itemStack, Action action) {
        if (action.name().contains("LEFT")) {
            player.chat("/staritems");
        } else if (action.name().contains("RIGHT")) {
            StarItemFeature feature = FeatureManager.getInstance().getByClass(StarItemFeature.class);
            List<StarItem> adminItems = new ArrayList<>(feature.getManager().getCurrentItems());
            adminItems.removeIf(item -> (!(item instanceof org.infusedpvp.features.types.staritems.data.impl.helmet.FlamingHallowStarItem) && !(item instanceof org.infusedpvp.features.types.staritems.data.impl.HybridShardStarItem)));
            if (!RandomUtil.getChance(50.0D)) {
                StarItem starItem = adminItems.get(RandomUtil.getRandInt(0, adminItems.size() - 1));
                ItemStack itemStack1 = starItem.getStarItemAsItem();
                InvUtil.addItems(player, itemStack1);
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage(StringUtil.color("&c&lMystery &e&lStar &c&lItem &8⤖ &7" + player.getDisplayName() + " &7has won a " + starItem.getDisplayName() + "&7."));
                Bukkit.broadcastMessage("");
                return true;
            }
            PartnerItem adminItem = FeatureManager.getInstance().getByClass(PartnerItemFeature.class).getManager().getByClass(GrapplerItem.class);
            ItemStack item = adminItem.getItem();
            InvUtil.addItems(player, item);
            Bukkit.broadcastMessage("");
            Bukkit.broadcastMessage(StringUtil.color("&c&lMystery &e&lStar &c&lItem &8⤖ &7" + player.getDisplayName() + " &7has won a " + adminItem.getDisplayName() + "&7."));
            Bukkit.broadcastMessage("");
            return true;
        }
        return false;
    }
}


