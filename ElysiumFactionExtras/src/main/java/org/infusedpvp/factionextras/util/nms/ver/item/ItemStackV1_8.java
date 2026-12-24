package org.infusedpvp.factionextras.util.nms.ver.item;

import net.minecraft.server.v1_8_R3.ItemStack;
import org.infusedpvp.factionextras.util.nms.item.NMSItemStack;
import org.infusedpvp.factionextras.util.nms.item.NMSItemStack;

public class ItemStackV1_8 implements NMSItemStack {
    private final ItemStack stack;

    public ItemStackV1_8(ItemStack itemStack) {
        this.stack = itemStack;
    }

    public Object getHandle() {
        return this.stack;
    }
}