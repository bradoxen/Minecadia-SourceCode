package org.infusedpvp.factionextras.util.nms.world;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.factionextras.util.nms.NMSObject;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunkProvider;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSTileEntity;

public interface NMSWorld extends NMSObject {
    NMSChunkProvider getChunkProvider();

    int getMinHeight();

    void refreshBlockAt(Player paramPlayer, Position paramPosition);

    void setTypeQuickly(Location paramLocation, Material paramMaterial, byte paramByte);

    NMSTileEntity getTileEntity(Position paramPosition);

    void animateChest(NMSTileEntity paramNMSTileEntity, boolean paramBoolean);

    void playEffect(Location paramLocation, String paramString, int paramInt);

    Position findTargetedBlock(Player paramPlayer, double paramDouble);
}