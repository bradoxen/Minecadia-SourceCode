package org.infusedpvp.factionextras.util.nms.ver.item;

import net.minecraft.server.v1_8_R3.Block;
import net.minecraft.server.v1_8_R3.Item;
import net.minecraft.server.v1_8_R3.ItemStack;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.item.NMSItem;
import org.infusedpvp.factionextras.util.nms.item.NMSItemStack;
import org.infusedpvp.factionextras.util.nms.block.NMSBlock;
import org.infusedpvp.factionextras.util.nms.item.NMSItem;
import org.infusedpvp.factionextras.util.nms.item.NMSItemStack;

public class ItemV1_8 implements NMSItem {
    private final Item item;

    public ItemV1_8(Item item) {
        this.item = item;
    }

    public Object getHandle() {
        return this.item;
    }

    public float getDestroySpeed(NMSItemStack itemStack, NMSBlock block) {
        return this.item.getDestroySpeed((ItemStack) itemStack.getHandle(), (Block) block.getHandle());
    }

    public NMSItemStack newStack(int amount) {
        return new ItemStackV1_8(new ItemStack(this.item, amount));
    }
}