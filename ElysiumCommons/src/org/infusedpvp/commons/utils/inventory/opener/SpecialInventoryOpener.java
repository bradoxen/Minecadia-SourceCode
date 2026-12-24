
package org.infusedpvp.commons.utils.inventory.opener;

import com.google.common.collect.ImmutableList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.infusedpvp.commons.utils.inventory.InventoryManager;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;

public class SpecialInventoryOpener implements org.infusedpvp.commons.utils.inventory.opener.InventoryOpener {
    private static final List<InventoryType> SUPPORTED;

    public SpecialInventoryOpener() {
    }

    public Inventory open(SmartInventory inv, Player player) {
        InventoryManager manager = inv.getManager();
        Inventory handle = Bukkit.createInventory(player, inv.getType(), inv.getTitle());
        this.fill(handle, (InventoryContents)manager.getContents(player).get());
        player.openInventory(handle);
        return handle;
    }

    public boolean supports(InventoryType type) {
        return SUPPORTED.contains(type);
    }

    static {
        SUPPORTED = ImmutableList.of(InventoryType.FURNACE, InventoryType.WORKBENCH, InventoryType.DISPENSER, InventoryType.DROPPER, InventoryType.ENCHANTING, InventoryType.BREWING, InventoryType.ANVIL, InventoryType.BEACON, InventoryType.HOPPER);
    }
}
