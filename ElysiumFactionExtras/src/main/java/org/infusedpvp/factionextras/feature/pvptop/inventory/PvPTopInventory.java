package org.infusedpvp.factionextras.feature.pvptop.inventory;

import com.massivecraft.factions.Faction;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.*;
import org.infusedpvp.factionextras.feature.pvptop.manager.PointsManager;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.factionextras.util.SkullUtils;
import org.infusedpvp.modules.utils.FactionUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PvPTopInventory implements InventoryProvider {

    @Getter
    private final SmartInventory inventory;
    private final List<Faction> topFactions;
    private final PointsManager pointsManager;

    public PvPTopInventory(List<Faction> topFactions, PointsManager pointsManager) {
        this.topFactions = topFactions;
        this.pointsManager = pointsManager;
        this.inventory = SmartInventory.builder().size(4, 9).title(StringUtil.color("&8Top 18 Factions")).provider(this).build();

    }

    @Override
    public void init(Player player, InventoryContents contents) {
        contents.fillBorders(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE, (byte) 7)));
        Pagination pagination = contents.pagination();
        ClickableItem[] items = new ClickableItem[topFactions.size()];

        for (int i = 0; i < topFactions.size(); i++) {
            Faction faction = topFactions.get(i);
            ItemBuilder itemBuilder = makeFactionButton(player, faction, i);

            items[i] = ClickableItem.empty(itemBuilder);
        }

        pagination.setItems(items);
        pagination.setItemsPerPage(18);

        pagination.addToIterator(contents.newIterator(SlotIterator.Type.HORIZONTAL, SlotPos.of(1, 0)));
    }

    public ItemBuilder makeFactionButton(Player you, Faction faction, int position) {
        ItemBuilder builder = new ItemBuilder(faction != null && faction.getFPlayerLeader() != null ? SkullUtils.fromName(SkullUtils.Type.ITEM, faction.getFPlayerLeader().getName()) : SkullUtils.fromUrl(SkullUtils.Type.ITEM, "http://textures.minecraft.net/texture/6f00991ae79cac34e358357c13db69ca6fed82b8a59a92189f3fe4fdb2e4e589"));
        if (faction == null) {
            builder.name("&c&l???");
            return builder;
        }
        if (faction.getFPlayerLeader() == null) return builder.lore("&c&l???");
        position = position + 1;
        builder.name(FactionUtils.getRelationTo(faction, FactionUtils.getFaction(you)).getColor() + faction.getTag() + "&7 (Rank: #" + (position) + "&7)");
        builder.lore("",
                "&a&lLeader",
                "&f " + faction.getFPlayerLeader().getName(),
                "",
                "&a&lStatistics"
        );
        for (PointsSource pointsSource : PointsSource.values()) {
            String displayName = pointsSource.getDisplayName();
            String additionalInfo = getInfo(displayName);

            builder.lore("&f&l • " + displayName + ": &f" + pointsManager.getPoints(faction, pointsSource) );
        }

        builder.lore("&f&l • &aTotal Points: &f" + pointsManager.getTotalPoints(faction));
        builder.lore("");
        if (position < 4) {
            if (position == 1) {
                builder.lore(
                        "&a&lRewards",
                        "&f&l • &f$150 Store Credit",
                        "&f&l • &fCustom Faction Tag",
                        "&f&l • &f3x Maxed PvP Sets",
                        "");
            }
            if (position == 2) {
                builder.lore(
                        "&a&lRewards",
                        "&f&l • &f$100 Store Credit",
                        "&f&l • &f2x Maxed PvP Sets",
                        "");
            }
            if (position == 3) {
                builder.lore(
                        "&a&lRewards",
                        "&f&l • &f$50 Store Credit",
                        "&f&l • &f1x Maxed PvP Sets",
                        "");
            }
        }
        return builder;
    }

    private @NotNull String getInfo(String displayName) {
        String additionalInfo = "";

        if (displayName.contains("Standing")) {
            additionalInfo = "&7 (+1 Every Reward Given)";
        } else if (displayName.contains("Stronghold")) {
            additionalInfo = "&7 (+5 Every 10 Minutes)";
        } else if (displayName.contains("King")) {
            additionalInfo = "&7 (+50 Every Capture)";
        } else if (displayName.contains("Event")) {
            additionalInfo = "&7 (+75 Every Win)";
        } else if (displayName.contains("Minigame")) {
            additionalInfo = "&7 (+5 Every Win)";
        }
        return additionalInfo;
    }

}
