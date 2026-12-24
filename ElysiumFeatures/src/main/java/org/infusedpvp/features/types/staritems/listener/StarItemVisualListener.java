package org.infusedpvp.features.types.staritems.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import net.minecraft.server.v1_8_R3.Container;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class StarItemVisualListener extends PacketAdapter {
    private final StarItemFeature feature;

    public StarItemVisualListener(StarItemFeature feature) {
        super(FeaturesPlugin.getInstance(), PacketType.Play.Server.ENTITY_EQUIPMENT, PacketType.Play.Server.SET_SLOT, PacketType.Play.Server.WINDOW_ITEMS);
        this.feature = feature;
    }

    public void onPacketSending(PacketEvent event) {
        Player observing = event.getPlayer();
        if (event.getPacket().getType() == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            PacketContainer packet = event.getPacket();
            ItemStack itemStack = packet.getItemModifier().read(0);

            int slot = packet.getIntegers().read(1);

            if (slot != 4)
                return;

            if (itemStack == null || !MaterialList.ARMOR.hasMaterial(itemStack.getType()))
                return;

            StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(itemStack);

            if (starItem == null || !starItem.isViewable() || starItem.isUpdate())
                return;

            event.getPacket().getItemModifier().write(0, buildViewableStack(itemStack));
        } else if (event.getPacket().getType() == PacketType.Play.Server.SET_SLOT) {
            PacketContainer packet = event.getPacket();
            int windowId = packet.getIntegers().read(0);
            int slot = packet.getIntegers().read(1);

            if (slot != 5)
                return;

            Container contain = (((CraftPlayer) observing).getHandle()).defaultContainer;

            if (contain == null || contain.windowId != windowId || observing.getGameMode().equals(GameMode.CREATIVE))
                return;

            ItemStack itemStack = packet.getItemModifier().read(0);
            if (itemStack == null || !MaterialList.ARMOR.hasMaterial(itemStack.getType()))
                return;

            StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(itemStack);
            if (starItem == null || !starItem.isViewable() || starItem.isUpdate())
                return;

            event.getPacket().getItemModifier().write(0, buildViewableStack(itemStack));
        } else if (event.getPacket().getType() == PacketType.Play.Server.WINDOW_ITEMS) {
            int slot = event.getPacket().getIntegers().read(0);
            if (slot != (((CraftPlayer) observing).getHandle()).defaultContainer.windowId)
                return;

            ItemStack[] items = event.getPacket().getItemArrayModifier().read(0);
            if (items != null && items.length >= 4) {
                ItemStack helmet = items[5];

                if (helmet == null || helmet.getType().equals(Material.AIR))
                    return;

                StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(helmet);

                if (starItem == null || !starItem.isViewable() || starItem.isUpdate())
                    return;

                items[5] = buildViewableStack(helmet);
                event.getPacket().getItemArrayModifier().write(0, items);
            }
        }
    }

    public ItemStack buildViewableStack(ItemStack itemStack) {
        ItemBuilder builder = new ItemBuilder(itemStack);
        StarItem item = this.feature.getManager().getStarItemEquippedToItemStack(builder);

        builder.type(item.getDisplayMaterial().getType());
        builder.setDurability((short) 0);
        builder.lore("&7Durability: " + (itemStack.getType().getMaxDurability() - itemStack.getDurability()) + "/" + itemStack.getType().getMaxDurability());

        if (item.getName().contains("Santas_Beard"))
            builder.durability(7);

        return builder;
    }
}


