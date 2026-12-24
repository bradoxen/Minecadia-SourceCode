package org.infusedpvp.features.types.staritems.task;

import com.golfing8.winespigot.armorequip.ArmorType;

import java.beans.ConstructorProperties;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PacketPlayOutSetSlot;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class StarItemUpdateTask implements Runnable {
    private final StarItemFeature feature;

    @ConstructorProperties({"feature"})
    public StarItemUpdateTask(StarItemFeature feature) {
        this.feature = feature;
    }

    public void run() {
        List<UUID> uuids = new ArrayList<>(this.feature.getManager().getAppliedStarItemsByUUID().keySet());
        for (UUID uuid : uuids) {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null || !player.isOnline())
                continue;

            if (player.getGameMode() != GameMode.SURVIVAL)
                continue;

            if (this.feature.getManager().getStarItemsOnPlayer(player) != null) {
                List<StarItem> items = new ArrayList<>(this.feature.getManager().getStarItemsOnPlayer(player));
                for (StarItem item : items) {
                    if (!item.isUpdate())
                        continue;

                    int pos = RandomUtil.getRandInt(0, item.getUpdating().size() - 1);
                    int slot = getSlotOfItem(player.getInventory().getArmorContents(), item);
                    if (slot == -1)
                        continue;

                    ItemStack itemStack = player.getInventory().getArmorContents()[slot];
                    if (itemStack == null || itemStack.getType() == Material.AIR || ArmorType.matchType(itemStack) == null)
                        continue;

                    updateForPlayer(player, ArmorType.matchType(itemStack).getSlot(), buildViewableStack(itemStack, pos));

                    for (Player player1 : PlayerUtils.getNearbyPlayers(player.getLocation(), 25.0D, 25.0D, 25.0D)) {
                        if (player1 == player)
                            continue;

                        updateForOnline(player1, player, slot, buildViewableStack(itemStack, pos));
                    }
                }
            }
        }
    }

    private void updateForOnline(Player observer, Player other, int slot, ItemStack content) {
        PacketPlayOutEntityEquipment entityEquipment = new PacketPlayOutEntityEquipment(other.getEntityId(), slot + 1, CraftItemStack.asNMSCopy(content));
        (((CraftPlayer) observer).getHandle()).playerConnection.sendPacket(entityEquipment);
    }

    private void updateForPlayer(Player player, int armorSlot, ItemStack content) {
        EntityPlayer craft = ((CraftPlayer) player).getHandle();
        PacketPlayOutSetSlot slot = new PacketPlayOutSetSlot(craft.defaultContainer.windowId, armorSlot, CraftItemStack.asNMSCopy(content));
        craft.playerConnection.sendPacket(slot);
    }

    private ItemStack buildViewableStack(ItemStack stack, int pos) {
        ItemBuilder builder = new ItemBuilder(stack);
        StarItem item = this.feature.getManager().getStarItemEquippedToItemStack(builder);
        short dura = item.getUpdating().get(pos).getDurability();
        builder.type(item.getUpdating().get(pos).getType());
        builder.setDurability(dura);
        builder.durability(item.getUpdating().get(pos).getData().getData());

        if (item.getUpdating().get(pos).getType() == Material.LEATHER_BOOTS ||
                item.getUpdating().get(pos).getType() == Material.LEATHER_CHESTPLATE ||
                item.getUpdating().get(pos).getType() == Material.LEATHER_HELMET ||
                item.getUpdating().get(pos).getType() == Material.LEATHER_LEGGINGS) {

            LeatherArmorMeta meta = (LeatherArmorMeta) item.getUpdating().get(pos).getItemMeta();
            if (meta != null && meta.getColor() != null)
                builder.color(meta.getColor());

        }
        return builder;
    }

    private int getSlotOfItem(ItemStack[] inventory, StarItem item) {
        for (int i = 0; i < inventory.length; i++) {
            ItemStack currentItem = inventory[i];
            if (currentItem != null && this.feature.getManager().getStarItemEquippedToItemStack(currentItem) == item)
                return i;
        }
        return -1;
    }
}


 