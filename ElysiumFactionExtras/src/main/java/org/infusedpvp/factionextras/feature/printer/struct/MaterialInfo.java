package org.infusedpvp.factionextras.feature.printer.struct;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

@Getter
public class MaterialInfo {
    private final byte materialData;

    private final Material material;

    public MaterialInfo(byte materialData, Material material) {
        this.material = material;
        this.materialData = materialData;
    }

    public static MaterialInfo fromStack(ItemStack itemStack) {
        return new MaterialInfo((byte) itemStack.getDurability(), itemStack.getType());
    }

}