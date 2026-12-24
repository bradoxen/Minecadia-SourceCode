
package org.infusedpvp.commons.menu;

import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.callback.MenuCloseCallback;
import org.infusedpvp.commons.menu.callback.MenuOpenCallback;
import org.infusedpvp.commons.menu.mask.Mask;

public interface Menu {
    MenuType getType();

    String getTitle();

    int getSize();

    void show(Player var1);

    void close(Player var1);

    boolean isRefresh();

    void setRefresh(boolean var1);

    void buildInventory();

    void buildInventory(Player var1);

    void fill(Button var1);

    void fillSides(Button var1);

    Optional<Button> getButton(int var1);

    Menu addButton(Button var1);

    Menu setButton(int var1, Button var2);

    Optional<MenuCloseCallback> getCloseCallback();

    Menu setCloseCallback(MenuCloseCallback var1);

    Optional<MenuOpenCallback> getOpenCallback();

    Menu setOpenCallback(MenuOpenCallback var1);

    Menu apply(Mask var1);

    void clear();

    default void addButton(ItemStack itemStack) {
        this.addButton(Button.from(itemStack));
    }

    default void setButton(int index, ItemStack itemStack) {
        this.setButton(index, Button.from(itemStack));
    }
}
