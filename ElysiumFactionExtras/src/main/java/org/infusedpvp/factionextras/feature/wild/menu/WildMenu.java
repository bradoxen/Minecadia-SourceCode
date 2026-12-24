package org.infusedpvp.factionextras.feature.wild.menu;

import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.features.FeatureManager;

public class WildMenu implements InventoryProvider {
    @Getter
    private static final SmartInventory inventory = SmartInventory.builder()
            .id("wild-menu")
            .provider(new WildMenu())
            .size(5, 9)
            .title(ChatColor.DARK_GRAY + "Wild Menu")
            .build();


    private static final int[] SLOTS = {1, 7, 9, 10, 16, 17, 27, 28, 34, 35,  37, 43};
    private static final ItemStack TELEPORT = new ItemBuilder(Material.STORAGE_MINECART).name("&8» &a&lRandom Teleport &8«").lore(
            "",
            "&2 • &7Click this button to randomly teleport",
            "&2 • &7To a un-claimed location in the over world.",
            "",
            "&c&lNote: &fYou must be in a &aOver World&f to use this command!").glow();


    @Override
    public void init(Player player, InventoryContents contents) {

        for (int i : SLOTS) {
            contents.set(i, ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.LIME.getWoolData()).name(" ")));
        }

        contents.set(22, ClickableItem.of(TELEPORT, event -> {
            if (player.getWorld().getEnvironment() != World.Environment.NORMAL) return;

            FeatureManager.getInstance().getByClass(WildFeature.class).getManager().startSearcher(player, player.getWorld());
            player.closeInventory();
        }));


    }
}
