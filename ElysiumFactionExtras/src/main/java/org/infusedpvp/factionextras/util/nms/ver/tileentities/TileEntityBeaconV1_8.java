package org.infusedpvp.factionextras.util.nms.ver.tileentities;

import net.minecraft.server.v1_8_R3.TileEntityBeacon;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSTileEntityBeacon;

public class TileEntityBeaconV1_8 extends TileEntityContainerV1_8 implements NMSTileEntityBeacon {
    private final TileEntityBeacon tileEntity;

    public TileEntityBeaconV1_8(TileEntityBeacon tileEntity) {
        super(tileEntity);
        this.tileEntity = tileEntity;
    }
}