package org.infusedpvp.factionextras.util.nms.packets;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.factionextras.util.nms.struct.Direction;
import org.infusedpvp.factionextras.util.nms.struct.Position;

public interface NMSInUseItem extends NMSPacket {
    Position getPosition();

    Direction getFace();

    ItemStack getItemStack(Player paramPlayer);
}
