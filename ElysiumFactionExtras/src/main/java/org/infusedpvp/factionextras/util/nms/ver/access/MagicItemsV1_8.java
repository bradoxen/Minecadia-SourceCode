package org.infusedpvp.factionextras.util.nms.ver.access;

import com.infusedpvp.commons.nbtapi.NBTCompound;
import com.infusedpvp.commons.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicItems;
import org.infusedpvp.factionextras.util.nms.access.NMSMagicItems;

public class MagicItemsV1_8 implements NMSMagicItems {
    public static EntityType translateNMSTypes(String nmsType) {
        switch (nmsType.toLowerCase()) {
            case "pigzombie":
                return EntityType.PIG_ZOMBIE;
            case "complexpart":
                return EntityType.COMPLEX_PART;
            case "cavespider":
                return EntityType.CAVE_SPIDER;
            case "irongolem":
            case "villagergolem":
                return EntityType.IRON_GOLEM;
            case "magmacube":
            case "lavaslime":
                return EntityType.MAGMA_CUBE;
            case "mushroomcow":
                return EntityType.MUSHROOM_COW;
            case "ozelot":
                return EntityType.OCELOT;
            case "entityhorse":
                return EntityType.HORSE;
        }
        return EntityType.valueOf(nmsType.toUpperCase());
    }

    public EntityType getSpawnerType(ItemStack stack) {
        if (stack == null)
            return EntityType.PIG;
        if (stack.getType() != Material.MOB_SPAWNER)
            return EntityType.PIG;
        if (!stack.hasItemMeta())
            return EntityType.PIG;
        NBTItem nbtItem = new NBTItem(stack);
        NBTCompound nbtCompound = nbtItem.getCompound("BlockEntityTag");
        if (nbtCompound == null) {
            if (nbtItem.hasKey("type").booleanValue())
                return translateNMSTypes(nbtItem.getString("type").toUpperCase());
            return EntityType.PIG;
        }
        if (nbtCompound.getString("EntityId") == null)
            return EntityType.PIG;
        return translateNMSTypes(nbtCompound.getString("EntityId").toUpperCase());
    }

    public int getRemainingItemDurability(ItemStack stack) {
        return (stack.getType().getMaxDurability() > 0) ? (stack.getType().getMaxDurability() - stack.getDurability()) : -1;
    }

    public boolean setRemainingItemDurability(ItemStack stack, int amount) {
        int remaining = getRemainingItemDurability(stack);
        if (remaining == -1)
            return false;
        stack.setDurability((short) (stack.getType().getMaxDurability() - amount));
        return (stack.getDurability() > stack.getType().getMaxDurability());
    }

    public void setUnbreakable(ItemMeta meta, boolean value) {
        meta.spigot().setUnbreakable(value);
    }
}
