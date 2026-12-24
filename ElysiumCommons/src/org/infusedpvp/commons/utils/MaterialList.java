package org.infusedpvp.commons.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum MaterialList {
    SPADE("Shovel", MaterialUtil.getSpades()),
    PICKAXE("Pickaxe", MaterialUtil.getPickaxes()),
    TOOLS("Tool", new MaterialList[]{SPADE, PICKAXE}),
    BOW("Bow", new Material[]{Material.BOW}),
    ROD("Fishing Rod", new Material[]{Material.FISHING_ROD}),
    AXE("Axe", MaterialUtil.getAxes()),
    SWORD("Sword", MaterialUtil.getSwords()),
    SWORD_BOWS("Sword & Bow", new MaterialList[]{BOW, SWORD}),
    SWORD_RODS("Sword & Rod", new MaterialList[]{ROD, SWORD}),
    SWORD_RODS_BOWS("Sword, Bow & Rod", new MaterialList[]{BOW, ROD, SWORD}),
    AXE_SWORD_RODS("Axe, Sword & Rod", new MaterialList[]{AXE, SWORD, ROD}),
    WEAPONS("Weapon", new MaterialList[]{BOW, ROD, AXE, SWORD}),
    MELEE_WEAPONS("Melee Weapon", new MaterialList[]{AXE, SWORD}),
    HELMET("Helmet", MaterialUtil.getHelmets()),
    CHESTPLATE("Chestplate", MaterialUtil.getChestplates()),
    LEGGINGS("Legging", MaterialUtil.getLeggings()),
    BOOTS("Boot", MaterialUtil.getBoots()),
    HELMET_BOOTS("Helmet & Boots", new MaterialList[]{HELMET, BOOTS}),
    HELMET_CHEST_LEGS("Helmet, Chestplate & Leggings", new MaterialList[]{HELMET, CHESTPLATE, LEGGINGS}),
    ARMOR("Armor", new MaterialList[]{HELMET, CHESTPLATE, LEGGINGS, BOOTS}),
    EVERYTHING("Equipment", new MaterialList[]{TOOLS, WEAPONS, ARMOR});

    private final String displayName;
    private final List<Material> materials;

    private MaterialList(String displayName, Material... materials) {
        this.displayName = displayName;
        if (materials == null) {
            this.materials = new ArrayList();
        } else {
            this.materials = new ArrayList(Arrays.asList(materials));
        }

    }

    private MaterialList(String displayName, MaterialList... children) {
        this(displayName, (Material[])null);
        Arrays.stream(children).forEach((child) -> {
            this.materials.addAll(child.materials);
        });
    }

    public static MaterialList fromItem(ItemStack itemStack) {
        return fromMaterial(itemStack.getType());
    }

    public static MaterialList fromMaterial(Material material) {
        return (MaterialList)Arrays.stream(values()).filter((materialList) -> {
            return materialList.hasMaterial(material);
        }).findFirst().orElse((Object)null);
    }

    public Material[] getMaterialArray() {
        return (Material[])this.materials.toArray(new Material[0]);
    }

    public boolean hasMaterial(Material material) {
        return this.materials.contains(material);
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public List<Material> getMaterials() {
        return this.materials;
    }
}
