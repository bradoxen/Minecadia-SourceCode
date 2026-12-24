package org.infusedpvp.factionextras.util.nms.packets;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.factionextras.util.nms.struct.Direction;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSInBlockPlace extends NMSPacket {
    ItemStack getItemStack(Player paramPlayer);

    Position getPosition();

    Direction getFace();
}