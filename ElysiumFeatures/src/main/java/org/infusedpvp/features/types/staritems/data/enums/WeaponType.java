package org.infusedpvp.features.types.staritems.data.enums;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum WeaponType {
    WOOD_AXE(Material.WOOD_AXE, Arrays.asList(Material.WOOD_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.GOLD_AXE, Material.DIAMOND_AXE)),
    STONE_AXE(Material.STONE_AXE, Arrays.asList(Material.WOOD_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.GOLD_AXE, Material.DIAMOND_AXE)),
    IRON_AXE(Material.IRON_AXE, Arrays.asList(Material.IRON_AXE, Material.GOLD_AXE, Material.DIAMOND_AXE)),
    GOLD_AXE(Material.GOLD_AXE, Arrays.asList(Material.GOLD_AXE, Material.DIAMOND_AXE)),
    WOOD_PICKAXE(Material.WOOD_PICKAXE, Arrays.asList(Material.WOOD_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE, Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE)),
    STONE_PICKAXE(Material.STONE_PICKAXE, Arrays.asList(Material.WOOD_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE, Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE)),
    IRON_PICKAXE(Material.IRON_PICKAXE, Arrays.asList(Material.IRON_PICKAXE, Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE)),
    GOLD_PICKAXE(Material.GOLD_PICKAXE, Arrays.asList(Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE)),
    WOOD_SPADE(Material.WOOD_SPADE, Arrays.asList(Material.WOOD_SPADE, Material.STONE_SPADE, Material.IRON_SPADE, Material.GOLD_SPADE, Material.DIAMOND_SPADE)),
    STONE_SPADE(Material.STONE_SPADE, Arrays.asList(Material.WOOD_SPADE, Material.STONE_SPADE, Material.IRON_SPADE, Material.GOLD_SPADE, Material.DIAMOND_SPADE)),
    IRON_SPADE(Material.IRON_SPADE, Arrays.asList(Material.IRON_SPADE, Material.GOLD_SPADE, Material.DIAMOND_SPADE)),
    GOLD_SPADE(Material.GOLD_SPADE, Arrays.asList(Material.GOLD_SPADE, Material.DIAMOND_SPADE)),
    WOOD_HOE(Material.WOOD_HOE, Arrays.asList(Material.WOOD_HOE, Material.STONE_HOE, Material.IRON_HOE, Material.GOLD_HOE, Material.DIAMOND_HOE)),
    STONE_HOE(Material.STONE_HOE, Arrays.asList(Material.WOOD_HOE, Material.STONE_HOE, Material.IRON_HOE, Material.GOLD_HOE, Material.DIAMOND_HOE)),
    IRON_HOE(Material.IRON_HOE, Arrays.asList(Material.IRON_HOE, Material.GOLD_HOE, Material.DIAMOND_HOE)),
    GOLD_HOE(Material.GOLD_HOE, Arrays.asList(Material.GOLD_HOE, Material.DIAMOND_HOE)),
    WOOD_SWORD(Material.WOOD_SWORD, Arrays.asList(Material.WOOD_SWORD, Material.STONE_SWORD, Material.IRON_SWORD, Material.GOLD_SWORD, Material.DIAMOND_SWORD)),
    STONE_SWORD(Material.STONE_SWORD, Arrays.asList(Material.WOOD_SWORD, Material.STONE_SWORD, Material.IRON_SWORD, Material.GOLD_SWORD, Material.DIAMOND_SWORD)),
    IRON_SWORD(Material.IRON_SWORD, Arrays.asList(Material.IRON_SWORD, Material.GOLD_SWORD, Material.DIAMOND_SWORD)),
    GOLD_SWORD(Material.GOLD_SWORD, Arrays.asList(Material.GOLD_SWORD, Material.DIAMOND_SWORD));

    private final Material originalMaterial;

    private final List<Material> correspondingMaterials;

    WeaponType(Material originalMaterial, List<Material> correspondingMaterials) {
        this.originalMaterial = originalMaterial;
        this.correspondingMaterials = correspondingMaterials;
    }

    public static Material getCorrespondingMaterial(ItemStack itemStack, Material gemMaterial) {
        if (itemStack == null || itemStack.getType() == Material.AIR || gemMaterial == null)
            return null;
        WeaponType currentType = fromPossibleType(itemStack.getType());
        if (currentType == null)
            return null;
        for (Material correspondingMaterial : currentType.getCorrespondingMaterials()) {
            if (correspondingMaterial != currentType.getOriginalMaterial() && correspondingMaterial == gemMaterial)
                return correspondingMaterial;
        }
        return null;
    }

    public static WeaponType fromPossibleType(Material material) {
        return Arrays.stream(values())
                .filter(weaponType -> (weaponType.getOriginalMaterial() == material))
                .findFirst()
                .orElse(null);
    }

    public Material getOriginalMaterial() {
        return this.originalMaterial;
    }

    public List<Material> getCorrespondingMaterials() {
        return this.correspondingMaterials;
    }
}


 