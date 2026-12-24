
package org.infusedpvp.commons.utils.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.opener.InventoryOpener;

public class SmartInventory {
    private final org.infusedpvp.commons.utils.inventory.InventoryManager manager;
    private String id;
    private String title;
    private InventoryType type;
    private int rows;
    private int columns;
    private boolean closeable;
    private InventoryProvider provider;
    private SmartInventory parent;
    private List<org.infusedpvp.commons.utils.inventory.InventoryListener<? extends Event>> listeners;
    private boolean clickable;
    private boolean listenForPlayerInventoryClick;

    private SmartInventory(org.infusedpvp.commons.utils.inventory.InventoryManager manager) {
        this.manager = manager;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Inventory open(Player player) {
        return this.open(player, 0);
    }

    public Inventory open(Player player, int page) {
        Optional<SmartInventory> oldInv = this.manager.getInventory(player);
        oldInv.ifPresent((inv) -> {
            inv.getListeners().stream().filter((listener) -> {
                return listener.getType() == InventoryCloseEvent.class;
            }).forEach((listener) -> {
                listener.accept(new InventoryCloseEvent(player.getOpenInventory()));
            });
            this.manager.setInventory(player, (SmartInventory)null);
        });
        InventoryContents contents = new InventoryContents.Impl(this, player);
        contents.pagination().page(page);
        this.manager.setContents(player, contents);
        this.provider.init(player, contents);
        InventoryOpener opener = (InventoryOpener)this.manager.findOpener(this.type).orElseThrow(() -> {
            return new IllegalStateException("No opener found for the inventory type " + this.type.name());
        });
        Inventory handle = opener.open(this, player);
        this.manager.setInventory(player, this);
        return handle;
    }

    public void close(Player player) {
        this.listeners.stream().filter((listener) -> {
            return listener.getType() == InventoryCloseEvent.class;
        }).forEach((listener) -> {
            listener.accept(new InventoryCloseEvent(player.getOpenInventory()));
        });
        this.manager.setInventory(player, (SmartInventory)null);
        player.closeInventory();
        this.manager.setContents(player, (InventoryContents)null);
    }

    public Optional<SmartInventory> getParent() {
        return Optional.ofNullable(this.parent);
    }

    List<org.infusedpvp.commons.utils.inventory.InventoryListener<? extends Event>> getListeners() {
        return this.listeners;
    }

    public org.infusedpvp.commons.utils.inventory.InventoryManager getManager() {
        return this.manager;
    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public InventoryType getType() {
        return this.type;
    }

    public int getRows() {
        return this.rows;
    }

    public int getColumns() {
        return this.columns;
    }

    public boolean isCloseable() {
        return this.closeable;
    }

    public void setCloseable(boolean closeable) {
        this.closeable = closeable;
    }

    public InventoryProvider getProvider() {
        return this.provider;
    }

    public boolean isClickable() {
        return this.clickable;
    }

    public boolean isListenForPlayerInventoryClick() {
        return this.listenForPlayerInventoryClick;
    }

    public void setListenForPlayerInventoryClick(boolean listenForPlayerInventoryClick) {
        this.listenForPlayerInventoryClick = listenForPlayerInventoryClick;
    }

    public static final class Builder {
        private final List<org.infusedpvp.commons.utils.inventory.InventoryListener<? extends Event>> listeners;
        private String id;
        private String title;
        private InventoryType type;
        private int rows;
        private int columns;
        private boolean closeable;
        private boolean clickable;
        private boolean listenForPlayerInventoryClick;
        private org.infusedpvp.commons.utils.inventory.InventoryManager manager;
        private InventoryProvider provider;
        private SmartInventory parent;

        private Builder() {
            this.listeners = new ArrayList();
            this.id = "unknown";
            this.title = "";
            this.type = InventoryType.CHEST;
            this.rows = 6;
            this.columns = 9;
            this.closeable = true;
            this.clickable = false;
            this.listenForPlayerInventoryClick = false;
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder type(InventoryType type) {
            this.type = type;
            return this;
        }

        public Builder listenForPlayerInventoryClick(boolean listen) {
            this.listenForPlayerInventoryClick = listen;
            return this;
        }

        public Builder size(int rows, int columns) {
            this.rows = rows;
            this.columns = columns;
            return this;
        }

        public Builder closeable(boolean closeable) {
            this.closeable = closeable;
            return this;
        }

        public Builder provider(InventoryProvider provider) {
            this.provider = provider;
            return this;
        }

        public Builder parent(SmartInventory parent) {
            this.parent = parent;
            return this;
        }

        public Builder listener(org.infusedpvp.commons.utils.inventory.InventoryListener<? extends Event> listener) {
            this.listeners.add(listener);
            return this;
        }

        public Builder manager(org.infusedpvp.commons.utils.inventory.InventoryManager manager) {
            this.manager = manager;
            return this;
        }

        public Builder clickable(boolean clickable) {
            this.clickable = clickable;
            return this;
        }

        public SmartInventory build() {
            if (this.provider == null) {
                throw new IllegalStateException("The provider of the SmartInventory.Builder must be set.");
            } else {
                org.infusedpvp.commons.utils.inventory.InventoryManager manager = this.manager != null ? this.manager : CommonsPlugin.getInstance().getInventoryManager();
                if (manager == null) {
                    throw new IllegalStateException("The managers of the SmartInventory.Builder must be set, or the SmartInvs should be loaded as a plugin.");
                } else {
                    SmartInventory inv = new SmartInventory(manager);
                    inv.id = this.id;
                    inv.title = this.title;
                    inv.type = this.type;
                    inv.rows = this.rows;
                    inv.columns = this.columns;
                    inv.closeable = this.closeable;
                    inv.provider = this.provider;
                    inv.parent = this.parent;
                    inv.listeners = this.listeners;
                    inv.clickable = this.clickable;
                    inv.listenForPlayerInventoryClick = this.listenForPlayerInventoryClick;
                    return inv;
                }
            }
        }
    }
}
