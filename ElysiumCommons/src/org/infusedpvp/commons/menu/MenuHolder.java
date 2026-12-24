
package org.infusedpvp.commons.menu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {
    private Menu menu;
    private Inventory inventory;

    public MenuHolder() {
    }

    public Menu getMenu() {
        return this.menu;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public MenuHolder setMenu(Menu menu) {
        this.menu = menu;
        return this;
    }

    public MenuHolder setInventory(Inventory inventory) {
        this.inventory = inventory;
        return this;
    }
}
