package org.infusedpvp.commons.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class MaterialUtil {
    public MaterialUtil() {
    }

    public static boolean isEquipment(ItemStack itemStack) {
        return isEquipment(itemStack.getType());
    }

    public static boolean isEquipment(Material material) {
        return org.infusedpvp.commons.utils.MaterialList.EVERYTHING.hasMaterial(material);
    }

    public static boolean isArmor(ItemStack itemStack) {
        return isArmor(itemStack.getType());
    }

    public static boolean isArmor(Material material) {
        return org.infusedpvp.commons.utils.MaterialList.ARMOR.hasMaterial(material);
    }

    public static boolean isWeapon(ItemStack itemStack) {
        return isWeapon(itemStack.getType());
    }

    public static boolean isWeapon(Material material) {
        return org.infusedpvp.commons.utils.MaterialList.WEAPONS.hasMaterial(material);
    }

    public static Material[] getHelmets() {
        return new Material[]{Material.DIAMOND_HELMET, Material.GOLD_HELMET, Material.IRON_HELMET, Material.CHAINMAIL_HELMET, Material.LEATHER_HELMET};
    }

    public static Material[] getChestplates() {
        return new Material[]{Material.DIAMOND_CHESTPLATE, Material.GOLD_CHESTPLATE, Material.IRON_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE, Material.LEATHER_CHESTPLATE};
    }

    public static Material[] getLeggings() {
        return new Material[]{Material.DIAMOND_LEGGINGS, Material.GOLD_LEGGINGS, Material.IRON_LEGGINGS, Material.CHAINMAIL_LEGGINGS, Material.LEATHER_LEGGINGS};
    }

    public static Material[] getBoots() {
        return new Material[]{Material.DIAMOND_BOOTS, Material.GOLD_BOOTS, Material.IRON_BOOTS, Material.CHAINMAIL_BOOTS, Material.LEATHER_BOOTS};
    }

    public static Material[] getPickaxes() {
        return new Material[]{Material.DIAMOND_PICKAXE, Material.GOLD_PICKAXE, Material.IRON_PICKAXE, Material.STONE_PICKAXE, Material.WOOD_PICKAXE};
    }

    public static Material[] getSwords() {
        return new Material[]{Material.DIAMOND_SWORD, Material.GOLD_SWORD, Material.IRON_SWORD, Material.STONE_SWORD, Material.WOOD_SWORD, Material.DIAMOND_HOE};
    }

    public static Material[] getAxes() {
        return new Material[]{Material.DIAMOND_AXE, Material.GOLD_AXE, Material.IRON_AXE, Material.STONE_AXE, Material.WOOD_AXE, Material.DIAMOND_HOE};
    }

    public static Material[] getSpades() {
        return new Material[]{Material.DIAMOND_SPADE, Material.GOLD_SPADE, Material.IRON_SPADE, Material.STONE_SPADE, Material.WOOD_SPADE};
    }
}
