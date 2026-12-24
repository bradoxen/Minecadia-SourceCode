
package org.infusedpvp.commons.menu.type.confirmation;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ButtonCallback;
import org.infusedpvp.commons.menu.callback.MenuCloseCallback;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;

public class ConfirmationMenu extends ChestMenu {
    private final ButtonCallback onAccept;
    private final ButtonCallback onDecline;

    public ConfirmationMenu(String title, ItemStack infoStack, ButtonCallback onAccept, ButtonCallback onDecline) {
        this(title, infoStack, onAccept, onAccept, (MenuCloseCallback)null);
    }

    public ConfirmationMenu(String title, ItemStack infoStack, ButtonCallback onAccept, ButtonCallback onDecline, MenuCloseCallback closeCallback) {
        super(title, 3, closeCallback);
        this.onAccept = onAccept;
        this.onDecline = onDecline;
        this.setButton(4, Button.from(infoStack));
        this.setButton(12, new Button((new ItemBuilder(Material.EMERALD_BLOCK)).amount(1).name("&a[Click to Accept]"), (player, information) -> {
            this.close(player);
            onAccept.onClick(player, information);
        }));
        this.setButton(14, new Button((new ItemBuilder(Material.REDSTONE_BLOCK)).amount(1).name("&c[Click to Decline]"), (player, information) -> {
            this.close(player);
            onDecline.onClick(player, information);
        }));
    }
}
