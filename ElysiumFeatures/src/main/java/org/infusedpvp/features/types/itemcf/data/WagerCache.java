package org.infusedpvp.features.types.itemcf.data;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;

public class WagerCache {
    private static final LinkedList<ItemFlipWager> cache = new LinkedList<>();

    private static final ItemStack AIR = new ItemStack(Material.AIR);

    private static Menu menu;

    public static void openMenu(Player player) {
        if (menu == null)
            loadMenu();
        menu.show(player);
    }

    private static void loadMenu() {
        menu = new ChestMenu("All Past Wagers", 6);
        menu.fillSides(Button.PLACEHOLDER);
        for (int i = 0; i < 28; i++) {
            int finalI = i;
            menu.addButton(new Button(() -> {
                if (finalI + 1 > cache.size())
                    return AIR;
                ItemFlipWager wager = cache.get(finalI);
                if (wager == null)
                    return AIR;
                List<String> lore = new ArrayList<>();
                List<ItemStack> winningItems = Stream.concat(wager.getItemsOne().values().stream(), wager.getItemsTwo().values().stream()).collect(Collectors.toList());
                lore.add("&fWinner: " + wager.getWinner().getDisplayName());
                lore.add("&fLoser: " + wager.getLoser().getDisplayName());
                lore.add(" ");
                lore.add("&f&lItems:");
                for (int j = 0; j < winningItems.size(); j++) {
                    if (j < 7) {
                        lore.add(" &f" + ItemNames.lookup(winningItems.get(j)));
                    } else {
                        lore.add(" &7&o... and more");
                        break;
                    }
                }
                lore.add(" ");
                lore.add("&7Click to view this wager.");
                lore.add(" ");
                return new ItemBuilder(wager.getCurrent().getMaterial()).name("&f&l").lore(lore).flag(ItemFlag.HIDE_ATTRIBUTES);
            }, (player, information) -> {
                if (finalI + 1 > cache.size())
                    return;
                ItemFlipWager wager = cache.get(finalI);
                if (wager != null)
                    wager.getWinningMenu().show(player);
            }));
        }
        menu.setRefresh(true);
        menu.buildInventory();
    }

    public static void addToCache(ItemFlipWager wager) {
        cache.addFirst(wager);
    }
}


