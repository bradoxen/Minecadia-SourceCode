package org.infusedpvp.features.types.itemfilter;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;

import java.beans.ConstructorProperties;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.itemfilter.data.ItemFilter;
import org.infusedpvp.features.types.itemfilter.data.ItemFilterCategory;

@CommandAlias("itemfilter|filter")
@CommandPermission("command.itemfilter")
public class ItemFilterCommand extends BaseCommand {
    private final ItemFilterFeature itemFilterFeature;

    @ConstructorProperties({"itemFilterFeature"})
    public ItemFilterCommand(ItemFilterFeature itemFilterFeature) {
        this.itemFilterFeature = itemFilterFeature;
    }

    @HelpCommand
    public void onHelp(Player player) {
        player.sendMessage(this.itemFilterFeature.prefix("&cUsage: /itemfilter <edit;toggle;add;remove> (item)"));
    }

    @Subcommand("edit")
    public void onEdit(Player player) {
        ItemFilter itemFilter = this.itemFilterFeature.getFilter(player, true);
        Menu menu = itemFilter.getTypesMenu();

        menu.show(player);
    }

    @Subcommand("toggle")
    public void onToggle(Player player) {
        ItemFilter itemFilter = this.itemFilterFeature.getFilter(player, true);
        itemFilter.setEnabled(!itemFilter.isEnabled());
        player.sendMessage(this.itemFilterFeature.prefix("Your filter is now {0}&7.", itemFilter.isEnabled() ? "&aenabled" : "&cdisabled"));
        if (itemFilter.isEnabled()) {
            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
        } else {
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        }
    }

    @Subcommand("add")
    @CommandCompletion("@filterItems")
    public void onAdd(Player player, String itemName) {
        try {
            String s = itemName;
            switch (s) {
                case "healthpotion":
                case "healthpot":
                case "healpotion":
                case "healpot":
                    itemName = "sph2pot";
                    break;
            }
            ItemStack itemStack = FeaturesPlugin.getInstance().getEssentials().getItemDb().get(itemName, 1);
            if (itemStack == null || itemStack.getType() == Material.AIR)
                throw new Exception();
            ItemFilterCategory category = ItemFilterCategory.getByItem(itemStack);
            if (category == null) {
                player.sendMessage(this.itemFilterFeature.prefix("&cThe item '{0}' is unable to be filtered.", ItemNames.lookup(itemStack)));
                return;
            }
            ItemFilter itemFilter = this.itemFilterFeature.getFilter(player, true);
            if (itemFilter.add(itemStack)) {
                player.sendMessage(this.itemFilterFeature.prefix("Successfully added '{0}{1}&7' to your item filter.", category.getColor(), ItemNames.lookup(itemStack)));
            } else {
                player.sendMessage(this.itemFilterFeature.prefix("&cThe item '{0}{1}&c' was already added to your item filter.", category.getColor(), ItemNames.lookup(itemStack)));
            }
        } catch (Exception ex) {
            player.sendMessage(this.itemFilterFeature.prefix("&cUnable to find an item by the name of &c{0}.", itemName));
        }
    }

    @Subcommand("remove")
    @CommandCompletion("@filteredItems")
    public void onRemove(Player player, String itemName) {
        try {
            String s = itemName;
            switch (s) {
                case "healthpotion":
                case "healthpot":
                case "healpotion":
                case "healpot":
                    itemName = "sph2pot";
                    break;
            }
            ItemStack itemStack = FeaturesPlugin.getInstance().getEssentials().getItemDb().get(itemName, 1);
            if (itemStack == null || itemStack.getType() == Material.AIR)
                throw new Exception();
            itemStack.setAmount(1);
            ItemFilterCategory category = ItemFilterCategory.getByItem(itemStack);
            if (category == null) {
                player.sendMessage(this.itemFilterFeature.prefix("&cThe item '{0}' is unable to be filtered.", ItemNames.lookup(itemStack)));
                return;
            }
            ItemFilter itemFilter = this.itemFilterFeature.getFilter(player, true);
            if (itemFilter.remove(itemStack)) {
                player.sendMessage(this.itemFilterFeature.prefix("Successfully remove '{0}{1}&7' from your item filter.", category.getColor(), ItemNames.lookup(itemStack)));
            } else {
                player.sendMessage(this.itemFilterFeature.prefix("&cThe item '{0}{1}&c' was not added to your item filter.", category.getColor(), ItemNames.lookup(itemStack)));
            }
        } catch (Exception ex) {
            player.sendMessage(this.itemFilterFeature.prefix("&cUnable to find an item by the name of &c{0}.", itemName));
        }
    }
}


 