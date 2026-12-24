package org.infusedpvp.factionextras.util.nms.ver.packets;

import net.minecraft.server.v1_8_R3.PacketPlayInSetCreativeSlot;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.factionextras.util.nms.packets.NMSInSetCreativeSlot;

public class InSetCreativeSlotV1_8 implements NMSInSetCreativeSlot {
    private final PacketPlayInSetCreativeSlot packet;

    public InSetCreativeSlotV1_8(PacketPlayInSetCreativeSlot packet) {
        this.packet = packet;
    }

    public Object getHandle() {
        return this.packet;
    }

    public ItemStack getItemStack() {
        return CraftItemStack.asBukkitCopy(this.packet.getItemStack());
    }

    public int getSlot() {
        return this.packet.a();
    }
}