
package org.infusedpvp.commons.utils.inventory;

import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryType;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;

public abstract class InfusedInventory implements InventoryProvider {
    private final String title;
    private final int rows;
    private final int columns;
    protected Optional<InventoryListener> listener = Optional.empty();
    protected boolean clickable = false;

    public InfusedInventory(String title, int size) {
        this.title = title;
        this.rows = size / 9;
        this.columns = 9;
    }

    public InfusedInventory(String title, int rows, int columns) {
        this.title = title;
        this.rows = rows;
        this.columns = columns;
    }

    public InfusedInventory(String title, int rows, int columns, InventoryListener<Listener> listener) {
        this.title = title;
        this.rows = rows;
        this.columns = columns;
        this.listener = Optional.of(listener);
    }

    public InfusedInventory(String title, int size, InventoryListener<Listener> listener) {
        this.title = title;
        this.rows = size / 9;
        this.columns = 9;
        this.listener = Optional.of(listener);
    }

    public InfusedInventory(String title, int rows, int columns, InventoryListener<Listener> listener, boolean clickable) {
        this.title = title;
        this.rows = rows;
        this.columns = columns;
        this.listener = Optional.of(listener);
        this.clickable = clickable;
    }

    public SmartInventory build() {
        return this.listener.isPresent() ? SmartInventory.builder().type(InventoryType.CHEST).size(this.rows, this.columns).provider(this).manager(CommonsPlugin.getInstance().getInventoryManager()).listener((InventoryListener)this.listener.get()).clickable(this.clickable).title(this.title).build() : SmartInventory.builder().type(InventoryType.CHEST).size(this.rows, this.columns).provider(this).manager(CommonsPlugin.getInstance().getInventoryManager()).clickable(this.clickable).title(this.title).build();
    }

    public void open(Player player) {
        this.build().open(player);
    }

    public abstract void init(Player var1, InventoryContents var2);

    public void update(Player player, InventoryContents contents) {
    }
}
