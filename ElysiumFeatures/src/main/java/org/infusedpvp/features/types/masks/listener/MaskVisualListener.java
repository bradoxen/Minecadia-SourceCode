package org.infusedpvp.features.types.masks.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.masks.data.Mask;

public class MaskVisualListener extends PacketAdapter {
    private final MasksFeature feature;

    public MaskVisualListener(MasksFeature feature) {
        super(FeaturesPlugin.getInstance(), PacketType.Play.Server.ENTITY_EQUIPMENT, PacketType.Play.Server.SET_SLOT, PacketType.Play.Server.WINDOW_ITEMS);
        this.feature = feature;
    }

    public void onPacketSending(PacketEvent event) {
        Player sender = event.getPlayer();
        PacketContainer packet = event.getPacket();
        PacketType packetType = event.getPacketType();
        if (packetType == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            int slot = packet.getIntegers().read(1);
            if (slot != 4)
                return;
            int entityId = packet.getIntegers().read(0);
            if (entityId == sender.getEntityId() && sender.getGameMode() != GameMode.SURVIVAL)
                return;
            ItemStack itemStack = packet.getItemModifier().read(0);
            if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
                return;
            Mask mask = this.feature.getMaskRegistry().getAttached(itemStack);
            if (new NBTItem(itemStack).hasKey("starType"))
                return;
            if (mask == null)
                return;
            packet.getItemModifier().write(0, mask.getMask(true));
        } else if (packetType == PacketType.Play.Server.SET_SLOT) {
            if (sender.getGameMode() != GameMode.SURVIVAL)
                return;
            int slot = packet.getIntegers().read(1);
            if (slot != 5)
                return;
            int windowId = packet.getIntegers().read(0);
            if (windowId != (((CraftPlayer) sender).getHandle()).defaultContainer.windowId)
                return;
            ItemStack itemStack = packet.getItemModifier().read(0);
            if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
                return;
            if (new NBTItem(itemStack).hasKey("starType"))
                return;
            Mask mask = this.feature.getMaskRegistry().getMask(itemStack);
            if (mask == null)
                return;
            packet.getItemModifier().write(0, ((ItemBuilder) mask.getMask(true)).enchantments(itemStack.getEnchantments()).lore(itemStack.getItemMeta().getLore()).name(itemStack.getItemMeta().getDisplayName()));
        }
        if (packetType == PacketType.Play.Server.WINDOW_ITEMS) {
            if (sender.getGameMode() != GameMode.SURVIVAL)
                return;
            int windowId2 = packet.getIntegers().read(0);
            if (windowId2 != (((CraftPlayer) sender).getHandle()).defaultContainer.windowId)
                return;
            ItemStack[] itemStacks = packet.getItemArrayModifier().read(0);
            if (itemStacks == null)
                return;
            ItemStack itemStack = itemStacks[5];
            if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
                return;
            if (new NBTItem(itemStack).hasKey("starType"))
                return;
            Mask mask = this.feature.getMaskRegistry().getAttached(itemStack);
            if (mask == null)
                return;
            ItemBuilder builder = ((ItemBuilder) mask.getMask(true)).enchantments(itemStack.getEnchantments());
            if (itemStack.getItemMeta().hasLore())
                builder.lore(itemStack.getItemMeta().getLore());
            if (itemStack.getItemMeta().hasDisplayName())
                builder.name(itemStack.getItemMeta().getDisplayName());
            itemStacks[5] = builder;
            packet.getItemArrayModifier().write(0, itemStacks);
        }
    }
}


