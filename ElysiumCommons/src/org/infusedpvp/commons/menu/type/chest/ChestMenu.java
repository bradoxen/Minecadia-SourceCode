
package org.infusedpvp.commons.menu.type.chest;

import java.util.Iterator;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.MenuHolder;
import org.infusedpvp.commons.menu.MenuManager;
import org.infusedpvp.commons.menu.MenuType;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.callback.MenuCloseCallback;
import org.infusedpvp.commons.menu.callback.MenuOpenCallback;
import org.infusedpvp.commons.menu.mask.Mask;
import org.infusedpvp.commons.utils.StringUtil;

public class ChestMenu implements Menu {
    private final String title;
    private final int size;
    private MenuCloseCallback closeCallback;
    private MenuOpenCallback openCallback;
    private MenuHolder menuHolder;
    private Button[] buttons;
    private boolean refresh;

    public ChestMenu(String title, int size) {
        this(title, size, (MenuCloseCallback)null);
    }

    public ChestMenu(String title, int size, MenuCloseCallback closeCallback) {
        this.title = title;
        this.size = size *= size % 9 == 0 ? 1 : 9;
        this.closeCallback = closeCallback;
        this.buttons = new Button[size];
    }

    public MenuType getType() {
        return MenuType.CHEST;
    }

    public String getTitle() {
        return this.title;
    }

    public int getSize() {
        return this.size;
    }

    public void show(Player player) {
        InventoryHolder openHolder = player.getOpenInventory().getTopInventory().getHolder();
        if (openHolder instanceof MenuHolder) {
            this.menuHolder = (MenuHolder)openHolder;
            Menu openMenu = this.menuHolder.getMenu();
            if (openMenu == this) {
                return;
            }

            this.menuHolder.setMenu(this);
        } else {
            this.menuHolder = (new MenuHolder()).setMenu(this);
        }

        Inventory inventory = Bukkit.createInventory(this.menuHolder, this.size, StringUtil.color(this.getTitle()));
        this.menuHolder.setInventory(inventory);
        this.buildInventory(player);
        player.openInventory(inventory);
        MenuManager.openMenus.put(player.getUniqueId(), this);
        this.getOpenCallback().ifPresent((openCallback) -> {
            openCallback.onOpen(this, player);
        });
    }

    public void close(Player player) {
        if (player.getOpenInventory() != null && player.getOpenInventory().getTopInventory() != null) {
            InventoryHolder holder = player.getOpenInventory().getTopInventory().getHolder();
            if (holder instanceof MenuHolder && holder == this.menuHolder) {
                player.closeInventory();
            }

        }
    }

    public void buildInventory() {
        if (this.menuHolder == null) {
            this.menuHolder = (new MenuHolder()).setMenu(this).setInventory(Bukkit.createInventory(this.menuHolder, this.size, StringUtil.color(this.getTitle())));
        }

        for(int i = 0; i < this.buttons.length; ++i) {
            Button button = this.buttons[i];
            if (button != null) {
                this.menuHolder.getInventory().setItem(i, button.getStack());
            }
        }

        Iterator var3 = this.menuHolder.getInventory().getViewers().iterator();

        while(var3.hasNext()) {
            HumanEntity humanEntity = (HumanEntity)var3.next();
            if (humanEntity instanceof Player) {
                ((Player)humanEntity).updateInventory();
            }
        }

    }

    public void buildInventory(Player player) {
        this.buildInventory();
        player.updateInventory();
    }

    public void fill(Button button) {
        for(int i = 0; i < this.buttons.length; ++i) {
            if (this.buttons[i] == null) {
                this.setButton(i, button);
            }
        }

    }

    public void fillSides(Button button) {
        int size = this.getSize();
        int rows = size / 9;
        if (rows >= 3) {
            int lr;
            for(lr = 0; lr <= 8; ++lr) {
                this.setButton(lr, button);
            }

            for(lr = 8; lr < size - 9; lr += 9) {
                int lastSlot = lr + 1;
                this.setButton(lr, button);
                this.setButton(lastSlot, button);
            }

            for(lr = size - 9; lr < size; ++lr) {
                this.setButton(lr, button);
            }
        }

    }

    public Optional<Button> getButton(int index) {
        return index >= 0 && index < this.buttons.length ? Optional.ofNullable(this.buttons[index]) : Optional.empty();
    }

    public Menu addButton(Button button) {
        int firstEmpty = this.getFirstEmptySlot();
        if (firstEmpty == -1) {
            return this;
        } else {
            this.buttons[firstEmpty] = button;
            return this;
        }
    }

    public Menu setButton(int index, Button button) {
        this.buttons[index] = button;
        return this;
    }

    public Optional<MenuCloseCallback> getCloseCallback() {
        return Optional.ofNullable(this.closeCallback);
    }

    public Menu setCloseCallback(MenuCloseCallback closeCallback) {
        this.closeCallback = closeCallback;
        return this;
    }

    public Optional<MenuOpenCallback> getOpenCallback() {
        return Optional.ofNullable(this.openCallback);
    }

    public ChestMenu setOpenCallback(MenuOpenCallback openCallback) {
        this.openCallback = openCallback;
        return this;
    }

    public Menu apply(Mask mask) {
        mask.apply(this);
        return this;
    }

    public void clear() {
        this.buttons = new Button[this.size];
    }

    private int getSlot(int x, int y) {
        return y * 9 + x;
    }

    public int getFirstEmptySlot() {
        for(int i = 0; i < this.buttons.length; ++i) {
            if (this.buttons[i] == null) {
                return i;
            }
        }

        return -1;
    }

    public boolean isRefresh() {
        return this.refresh;
    }

    public void setRefresh(boolean refresh) {
        this.refresh = refresh;
    }
}
