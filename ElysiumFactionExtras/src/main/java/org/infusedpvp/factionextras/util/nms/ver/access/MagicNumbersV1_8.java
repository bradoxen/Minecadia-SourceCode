package org.infusedpvp.factionextras.util.nms.ver.access;

import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicNumberAccess;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.item.NMSItem;
import org.infusedpvp.factionextras.util.nms.ver.block.BlockV1_8;
import org.infusedpvp.factionextras.util.nms.ver.item.ItemV1_8;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicNumberAccess;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.item.NMSItem;

public class MagicNumbersV1_8 implements NMSMagicNumberAccess {
    public NMSItem getItem(Material material) {
        return new ItemV1_8(CraftMagicNumbers.getItem(material));
    }

    public NMSBlock getBlock(Material material) {
        return new BlockV1_8(CraftMagicNumbers.getBlock(material));
    }
}