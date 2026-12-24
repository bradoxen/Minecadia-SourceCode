package org.infusedpvp.features.types.clickitems.items;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.adminitems.AdminItemFeature;
import org.infusedpvp.features.types.adminitems.data.AdminItem;
import org.infusedpvp.features.types.clickitems.ClickItem;

public class MysteryAdminItem extends ClickItem {
    public String getName() {
        return "mystery_admin_item";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.NETHER_STAR).name("&c&lMystery &c&lAdmin Item").lore(" ", "&fLeft click to view all", "&fpossible admin items.", "&fRight click me to receive", "&fa mystery admin item.", " ");
    }

    public boolean onClick(Player player, ItemStack itemStack, Action action) {
        if (action.name().contains("LEFT")) {
            player.chat("/adminitems");
        } else if (action.name().contains("RIGHT")) {
            AdminItemFeature feature = FeatureManager.getInstance().getByClass(AdminItemFeature.class);
            List<AdminItem> adminItems = new ArrayList<>(feature.getManager().getItems().values());
            adminItems.removeIf(adminItem -> (adminItem != feature.getManager().getByName("triton") && adminItem != feature.getManager().getByName("ace") && !adminItem.getId().contains("multi") && adminItem != feature.getManager().getByName("peace_keeper") && adminItem != feature.getManager().getByName("fish_stick")));
            AdminItem adminItem = adminItems.get(RandomUtil.getRandInt(0, adminItems.size() - 1));
            ItemStack item = adminItem.getItemStack();
            InvUtil.addItems(player, item);
            player.sendMessage(feature.prefix("&7You've received the {0} &7admin item!", ItemNames.lookup(item)));
            return true;
        }
        return false;
    }
}


