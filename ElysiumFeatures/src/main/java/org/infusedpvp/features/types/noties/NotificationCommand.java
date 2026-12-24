package org.infusedpvp.features.types.noties;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.menu.Menu;

@CommandAlias("notie|noti|notis|noties|notifications|settings")
@CommandPermission("command.notifications")
public class NotificationCommand extends BaseCommand {
    private final NotificationFeature notificationFeature;

    @ConstructorProperties({"notificationFeature"})
    public NotificationCommand(NotificationFeature notificationFeature) {
        this.notificationFeature = notificationFeature;
    }

    @Default
    public void onCommand(Player player) {
        Menu menu = this.notificationFeature.getMapFor(player).getMenu();
        menu.show(player);
    }
}


 