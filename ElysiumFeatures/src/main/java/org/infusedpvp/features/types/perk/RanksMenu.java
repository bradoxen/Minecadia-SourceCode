package org.infusedpvp.features.types.perk;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.types.perk.data.RankType;

public class RanksMenu implements InventoryProvider {
    public static SmartInventory getInventory() {
        return inventory;
    }

    private static final SmartInventory inventory = SmartInventory.builder()
            .id("ranks-list")
            .provider(new RanksMenu())
            .title(StringUtil.color("&8Ranks"))
            .size(3, 9)
            .build();

    public void init(Player player, InventoryContents contents) {
        contents.fillBorders(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(DyeColor.GRAY.getWoolData())));
        for (RankType type : RankType.values()) {
            ItemBuilder is = new ItemBuilder(type.build());
            is.flag(ItemFlag.HIDE_POTION_EFFECTS);
            is.flag(ItemFlag.HIDE_ATTRIBUTES);
            contents.set(type.getSlot() - 1, ClickableItem.of(is, event -> {
                if (player.hasPermission("infused.admin")) {
                    PlayerUtils.playSound(player, Sound.CHICKEN_EGG_POP, 1.0F);
                    player.getInventory().addItem(is);
                }
            }));
        }
    }
}


