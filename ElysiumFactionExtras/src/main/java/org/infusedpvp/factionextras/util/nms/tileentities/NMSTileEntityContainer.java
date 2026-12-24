package org.infusedpvp.factionextras.util.nms.tileentities;

import org.bukkit.inventory.Inventory;

public interface NMSTileEntityContainer extends NMSTileEntity {
    Inventory getInventory();
}