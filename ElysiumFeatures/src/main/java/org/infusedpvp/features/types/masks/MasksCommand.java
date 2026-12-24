package org.infusedpvp.features.types.masks;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.util.Comparator;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.features.types.masks.data.AncientMultiMask;
import org.infusedpvp.features.types.masks.data.Mask;
import org.infusedpvp.features.types.masks.data.MultiMask;

@CommandAlias("masks|viewmasks")
public class MasksCommand extends BaseCommand {
    private final MasksFeature feature;

    private Menu mainMenu;

    public MasksCommand(MasksFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        if (this.mainMenu == null)
            loadMenu();
        this.mainMenu.show(player);
    }

    private void loadMenu() {
        this.mainMenu = new ChestMenu("All Masks", 4);
        Set<Mask> masks = this.feature.getMaskRegistry().getMasks().values().stream().sorted(Comparator.comparing(mask -> mask.name)).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        for (Mask mask2 : masks) {
            if (mask2 instanceof org.infusedpvp.features.types.masks.type.FounderMask)
                continue;
            this.mainMenu.addButton(new Button(mask2.getMask(), (player, information) -> {
                if (player.isOp() && information.getClickType() == ClickType.SHIFT_RIGHT)
                    player.getInventory().addItem(mask2.getMask());
            }));
        }
        this.mainMenu.setButton(33, new Button(this.feature.getMaskRegistry().getRandomMaskItem(), (player, clickInformation) -> {
            if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(this.feature.getMaskRegistry().getRandomMaskItem());
        }));
        this.mainMenu.setButton(34, new Button(new AncientMultiMask().getMask(), (player, clickInformation) -> {
            if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(new AncientMultiMask().getMask());
        }));
        this.mainMenu.setButton(35, new Button(new MultiMask().getMask(), (player, information) -> {
            if (player.isOp() && information.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(new MultiMask().getMask());
        }));
        this.mainMenu.buildInventory();
    }
}


