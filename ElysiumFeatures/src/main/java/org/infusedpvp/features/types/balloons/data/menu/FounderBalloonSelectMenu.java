package org.infusedpvp.features.types.balloons.data.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.util.FounderBalloonUtils;

public class FounderBalloonSelectMenu implements InventoryProvider {
    public void setInventory(SmartInventory inventory) {
        this.inventory = inventory;
    }

    public SmartInventory getInventory() {
        return this.inventory;
    }

    private SmartInventory inventory = SmartInventory.builder().title(StringUtil.color("&7Select Your Balloons")).provider(this).size(1, 9).build();

    public void init(Player player, InventoryContents inventoryContents) {
        int iter = 0;
        for (Balloon balloon : FeatureManager.getInstance().getByClass(BalloonFeature.class).getManager().getRegisteredBalloons()) {
            if (balloon instanceof org.infusedpvp.features.types.balloons.data.impl.FounderBalloon)
                continue;
            ItemBuilder builder1 = new ItemBuilder(balloon.getDisplayItem());
            builder1.name(balloon.getDisplayName());
            builder1.lore("");
            builder1.lore("&7Click me to " + (FounderBalloonUtils.hasBalloon(player, balloon) ? "&cremove" : "&aadd") + " &7this balloon.");
            builder1.lore("");
            inventoryContents.set(iter, ClickableItem.of(builder1, event -> {
                if (FounderBalloonUtils.hasBalloon(player, balloon)) {
                    player.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You have removed the {0}&7.", balloon.getDisplayName()));
                    FounderBalloonUtils.removeBalloon(player, balloon);
                } else {
                    player.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You have added the {0}&7.", balloon.getDisplayName()));
                    FounderBalloonUtils.storeBalloon(player, balloon);
                }
                init(player, inventoryContents);
            }));
            iter++;
        }
    }
}


