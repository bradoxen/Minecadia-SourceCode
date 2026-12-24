package org.infusedpvp.features.types.adminitems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.features.types.adminitems.data.AdminItem;
import org.infusedpvp.features.types.adminitems.data.AdminItemCategory;

@CommandAlias("adminitems")
public class AdminItemsCommand extends BaseCommand {
    private final AdminItemFeature feature;

    public AdminItemsCommand(AdminItemFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        Collection<AdminItem> adminItems = this.feature.getManager().getItems().values();
        ChestMenu menu = new ChestMenu("Select a Category", 1);
        for (AdminItemCategory category : AdminItemCategory.values()) {
            ChestMenu categoryMenu = new ChestMenu("All Admin Items - 1/1", 2);
            categoryMenu.setButton(9, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(7), (paramPlayer, paramClickInformation) -> {

            }));
            categoryMenu.setButton(17, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(7), (paramPlayer, paramClickInformation) -> {

            }));
            categoryMenu.setButton(13, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different category"), (paramPlayer, paramClickInformation) -> {
                paramPlayer.closeInventory();
                menu.show(paramPlayer);
            }));
            List<AdminItem> filtered = adminItems.stream().filter(adminItem -> (adminItem.getCategory() == category)).collect(Collectors.toList());
            for (AdminItem item : filtered) {
                categoryMenu.addButton(new Button(item.getItemStack(), (player1, clickInformation) -> {
                    if (player1.isOp()) {
                        player1.getInventory().addItem(item.getItemStack().clone());
                        PlayerUtils.playSound(player1, Sound.CHICKEN_EGG_POP, 1.0F);
                    }
                }));
            }
            categoryMenu.buildInventory();
            menu.addButton(new Button(category.getDisplay(), (paramPlayer, paramClickInformation) -> {
                if (filtered.size() == 0) {
                    paramPlayer.sendMessage(this.feature.prefix("&cThere are no admin items in this category."));
                } else {
                    player.closeInventory();
                    categoryMenu.show(player);
                }
            }));
        }
        menu.buildInventory();
        menu.show(player);
    }
}


 