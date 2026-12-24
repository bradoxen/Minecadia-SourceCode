package org.infusedpvp.factionextras.util.nms.ver.tileentities;

import net.minecraft.server.v1_8_R3.TileEntityContainer;
import org.bukkit.inventory.Inventory;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSTileEntityContainer;

public class TileEntityContainerV1_8 extends TileEntityV1_8 implements NMSTileEntityContainer {
    private final TileEntityContainer tileEntity;

    public TileEntityContainerV1_8(TileEntityContainer tileEntity) {
        super(tileEntity);
        this.tileEntity = tileEntity;
    }

    public Inventory getInventory() {
        return this.tileEntity.getOwner().getInventory();
    }
}