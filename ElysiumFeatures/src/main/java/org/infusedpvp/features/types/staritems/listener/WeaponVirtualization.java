package org.infusedpvp.features.types.staritems.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;

public class WeaponVirtualization extends PacketAdapter {
    private final StarItemFeature starItemFeature;

    public StarItemFeature getStarItemFeature() {
        return this.starItemFeature;
    }

    private static final GameMode REQUIRED_GAME_MODE = GameMode.SURVIVAL;

    private static final Enchantment ENCHANTMENT_TYPE = Enchantment.DURABILITY;

    private static final int ENCHANTMENT_LEVEL = 10;

    public WeaponVirtualization(StarItemFeature starItemFeature) {
        super(FeaturesPlugin.getInstance(), PacketType.Play.Server.ENTITY_EQUIPMENT, PacketType.Play.Server.SET_SLOT, PacketType.Play.Server.WINDOW_ITEMS);
        this.starItemFeature = starItemFeature;
    }

    public void onPacketSending(PacketEvent event) {
        Player player = event.getPlayer();
        PacketContainer packet = event.getPacket();
        PacketType packetType = event.getPacketType();

        if (player.getGameMode() != REQUIRED_GAME_MODE)
            return;

        if (packetType == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            handleEntityEquipment(packet, player);

        } else if (packetType == PacketType.Play.Server.SET_SLOT) {
            handleSetSlot(packet);

        } else if (packetType == PacketType.Play.Server.WINDOW_ITEMS) {
            handleWindowItems(packet);
        }
    }

    private void handleEntityEquipment(PacketContainer packet, Player player) {
        int slot = packet.getIntegers().read(1);

        if (slot != 0)
            return;

        int entityId = packet.getIntegers().read(0);

        if (entityId == player.getEntityId())
            return;

        ItemStack itemStack = packet.getItemModifier().read(0);
        if (isValidStarItem(itemStack) && MaterialUtil.isWeapon(itemStack)) {
            Material weaponType = getWeaponType(itemStack);
            if (weaponType != null) {
                ItemBuilder builder = new ItemBuilder(itemStack)
                        .enchantments(itemStack.getEnchantments())
                        .type(weaponType);

                packet.getItemModifier().write(0, builder);
            }
        }
    }

    private void handleSetSlot(PacketContainer packet) {
        ItemStack itemStack = packet.getItemModifier().read(0);
        if (isValidStarItem(itemStack) && MaterialUtil.isWeapon(itemStack)) {
            Material weaponType = getWeaponType(itemStack);
            if (weaponType != null) {
                modifyItemStack(itemStack, weaponType);
                packet.getItemModifier().write(0, itemStack);
            }
        }
    }

    private void handleWindowItems(PacketContainer packet) {
        ItemStack[] itemStacks = packet.getItemArrayModifier().read(0);
        if (itemStacks != null) {
            for (int i = 0; i < itemStacks.length; i++) {
                ItemStack itemStack = itemStacks[i];
                if (isValidStarItem(itemStack) && MaterialUtil.isWeapon(itemStack)) {
                    Material weaponType = getWeaponType(itemStack);
                    if (weaponType != null) {
                        modifyItemStack(itemStack, weaponType);
                        itemStacks[i] = itemStack;
                    }
                }
            }
            packet.getItemArrayModifier().write(0, itemStacks);
        }
    }

    private boolean isValidStarItem(ItemStack itemStack) {
        return (itemStack != null && itemStack.getType() != Material.AIR &&
                this.starItemFeature.getManager().getStarItemEquippedToItemStack(itemStack) != null);
    }

    private Material getWeaponType(ItemStack itemStack) {
        return this.starItemFeature.getManager().getForWeapon(
                itemStack.getType(),
                this.starItemFeature.getManager().getStarItemEquippedToItemStack(itemStack));
    }

    private void modifyItemStack(ItemStack itemStack, Material weaponType) {
        itemStack.setType(weaponType);
        itemStack.addUnsafeEnchantment(ENCHANTMENT_TYPE, 10);
        itemStack.setDurability((short) 0);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        itemStack.setItemMeta(itemMeta);
    }
}


