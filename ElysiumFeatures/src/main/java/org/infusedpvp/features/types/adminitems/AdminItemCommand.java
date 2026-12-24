package org.infusedpvp.features.types.adminitems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.util.Arrays;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.adminitems.data.AdminItem;
import org.infusedpvp.features.types.adminitems.data.AdminItemCategory;

@CommandAlias("adminitem")
@CommandPermission("infused.admin")
public class AdminItemCommand extends BaseCommand {
    private final AdminItemFeature feature;

    public AdminItemCommand(AdminItemFeature feature) {
        this.feature = feature;
    }

    @HelpCommand("help")
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.feature.prefix("&cUsage: /adminitem <add;remove;give> <name> <category> (player)"));
    }

    @Subcommand("add")
    @CommandCompletion("@adminItemCategory")
    public void onAdd(Player player, String name, AdminItemCategory attemptedCategory) {
        name = name.toLowerCase();

        if (name.contains(" ")) {
            player.sendMessage(this.feature.prefix("&cThe name must not contain spaces!"));
            return;
        }

        ItemStack itemStack = player.getItemInHand();

        if (itemStack == null || itemStack.getType() == Material.AIR) {
            player.sendMessage(this.feature.prefix("&cYou must be holding an item."));
            return;
        }

        AdminItem adminItem = this.feature.getManager().getByName(name);

        if (attemptedCategory == null) {
            player.sendMessage(this.feature.prefix("&cThat category is invalid."));
            player.sendMessage(this.feature.prefix("&cValid Types: " + Arrays.toString(AdminItemCategory.values())));
            return;
        }

        if (adminItem != null) {
            player.sendMessage(this.feature.prefix("&cAn item by that name is already registered."));
            return;
        }

        itemStack.setAmount(1);
        this.feature.getManager().addItem(adminItem = new AdminItem(name, itemStack, attemptedCategory));
        player.sendMessage(this.feature.prefix("Successfully registered the item with the ID of '&a{0}&f'!", adminItem.getId()));
    }

    @Subcommand("remove")
    @CommandCompletion("@adminitems")
    public void onRemove(Player player, AdminItem adminItem) {
        this.feature.getManager().removeItem(adminItem);
        player.sendMessage(this.feature.prefix("&7Successfully removed the item with the ID of '&a{0}&7'!", adminItem.getId()));
    }

    @Subcommand("give")
    @CommandCompletion("@adminitems @players")
    public void onGive(CommandSender sender, AdminItem adminItem, @Optional OnlinePlayer targetPlayer) {
        Player target = (targetPlayer == null) ? (Player) sender : targetPlayer.getPlayer();
        target.getInventory().addItem(adminItem.getItemStack().clone());
    }
}


 