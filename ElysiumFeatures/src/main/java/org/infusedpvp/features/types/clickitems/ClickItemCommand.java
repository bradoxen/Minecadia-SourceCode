package org.infusedpvp.features.types.clickitems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;

import java.beans.ConstructorProperties;
import java.util.Collection;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("clickitem")
@CommandPermission("command.clickitem")
public class ClickItemCommand extends BaseCommand {
    private final ClickItemFeature clickItemFeature;

    @ConstructorProperties({"clickItemFeature"})
    public ClickItemCommand(ClickItemFeature clickItemFeature) {
        this.clickItemFeature = clickItemFeature;
    }

    @Default
    @CommandCompletion("@clickitems @players")
    public void onClickItem(CommandSender sender, ClickItem clickItem, @Optional OnlinePlayer targetPlayer, @Default("1") Integer amount) {
        try {
            Player player = null;
            if (targetPlayer != null) {
                player = targetPlayer.getPlayer();
            } else if (sender instanceof Player) {
                player = (Player) sender;
            }
            if (player != null) {
                ItemStack itemStack = clickItem.getItem();
                itemStack.setAmount(amount);
                InvUtil.addItems(player, itemStack);
                player.updateInventory();
                sender.sendMessage(this.clickItemFeature.prefix("You gave &e{0} &7{1}x {2}&7.", player.getName(), amount, itemStack.getItemMeta().getDisplayName()));
            }
        } catch (Throwable $ex) {
            throw $ex;
        }
    }

    @CommandPermission("clickitem.gui")
    @Subcommand("gui")
    public void onGuiCommand(Player player) {
        try {
            PaginatedMenu menu = new PaginatedMenu("Clickable Items", 5, 21);
            menu.fillSides(Button.PLACEHOLDER);
            Collection<ClickItem> clickItems = this.clickItemFeature.getClickItems().values();
            clickItems.forEach(clickItem -> menu.addButton(new Button(clickItem.getItem(), (paramPlayer, paramClickInformation) ->
                    InvUtil.addItems(player, clickItem.getItem()))));
            menu.buildInventory();
            menu.show(player);
        } catch (Throwable $ex) {
            throw $ex;
        }
    }
}


