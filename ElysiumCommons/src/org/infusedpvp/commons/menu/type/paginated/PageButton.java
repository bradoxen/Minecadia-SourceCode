
package org.infusedpvp.commons.menu.type.paginated;

import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ButtonCallback;
import org.infusedpvp.commons.utils.StringUtil;

public class PageButton extends Button {
    private final int delta;
    private final PaginatedMenu menu;

    public PageButton(int delta, PaginatedMenu menu) {
        this.delta = delta;
        this.menu = menu;
    }

    public ItemStack getStack() {
        boolean hasNext = this.hasNext();
        if (!hasNext) {
            return Button.PLACEHOLDER.getStack();
        } else {
            String name = (this.delta < 0 ? ChatColor.RED + "Previous" : ChatColor.GREEN + "Next") + " Page";
            return (new ItemBuilder(Material.PAPER)).name(name).lore("&7Click me to go to the " + StringUtil.strip(name.toLowerCase().split(" ")[0].trim()) + " &7page.");
        }
    }

    public Optional<ButtonCallback> getCallback() {
        return Optional.of((player, information) -> {
            if (this.hasNext()) {
                this.menu.switchPage(player, this.delta);
            }

        });
    }

    public boolean hasNext() {
        int page = this.menu.getCurrentPage() + this.delta;
        return page > 0 && this.menu.getPages() >= page;
    }

    public int getDelta() {
        return this.delta;
    }

    public PaginatedMenu getMenu() {
        return this.menu;
    }
}
