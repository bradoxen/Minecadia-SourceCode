package org.infusedpvp.features.types.balloons.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;

@CommandAlias("balloons")
public class BalloonsCommand extends BaseCommand {
    private final BalloonFeature feature;

    private ChestMenu menu;

    public BalloonsCommand(BalloonFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(Player player) {
        if (this.menu == null)
            buildMenu();
        this.menu.show(player);
    }

    public void buildMenu() {
        this.menu = new ChestMenu("All Available Balloons", 2);
        for (Balloon item : this.feature.getManager().getRegisteredBalloons()) {
            if (item instanceof org.infusedpvp.features.types.balloons.data.impl.FounderBalloon)
                continue;
            this.menu.addButton(new Button(item.getBalloonItemAsItem(), (player, clickInformation) -> {
                if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                    player.getInventory().addItem(item.getBalloonItemAsItem());
            }));
        }
        this.menu.buildInventory();
    }
}


 