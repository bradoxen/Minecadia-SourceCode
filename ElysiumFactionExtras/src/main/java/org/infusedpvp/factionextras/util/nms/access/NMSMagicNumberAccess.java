package org.infusedpvp.factionextras.util.nms.access;

import org.bukkit.Material;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.item.NMSItem;

public interface NMSMagicNumberAccess {
    NMSItem getItem(Material paramMaterial);

    NMSBlock getBlock(Material paramMaterial);
}