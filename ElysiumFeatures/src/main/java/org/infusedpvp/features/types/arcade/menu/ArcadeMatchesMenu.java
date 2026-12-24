package org.infusedpvp.features.types.arcade.menu;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

@Getter
public class ArcadeMatchesMenu implements InventoryProvider {

    private final SmartInventory inventory = SmartInventory.builder().title("Current Arcade Matches").size(3, 9).provider(this).build();

    public void init(Player player, InventoryContents inventoryContents) {
        for (MatchInfo info : FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager().getCurrentMatches())
            inventoryContents.add(getArcadeItem(info));
    }

    private ClickableItem getArcadeItem(MatchInfo info) {
        ItemBuilder builder = new ItemBuilder(Material.PAPER).name("&c" + info.getPlayer1().getName() + " vs. " + info.getPlayer2().getName());

        builder.lore("&cMatch Info: ");
        builder.lore("&c • Time: " + info.getTimeLeft() + "s");
        builder.lore("");
        builder.lore("&7Left-Click to teleport to " + info.getPlayer1().getName());
        builder.lore("&7Right-Click to teleport to " + info.getPlayer2().getName());

        return ClickableItem.of(builder, event -> {
            if (event.getClick().isLeftClick()) {
                event.getWhoClicked().teleport(info.getPlayer1().getLocation());
            } else {
                event.getWhoClicked().teleport(info.getPlayer2().getLocation());
            }
        });
    }
}


