package org.infusedpvp.factionextras.feature.sandbot.struct;

import lombok.Getter;
import org.bukkit.Material;

@Getter
public enum SandbotMode {
    SAND(Material.SAND, (byte) 0, "&eSand"),
    RED_SAND(Material.SAND, (byte) 1, "&cRed Sand"),
    GRAVEL(Material.GRAVEL, (byte) 0, "&7Gravel");

    private Material type;
    private byte value;
    private String modeName;

    SandbotMode(Material type, byte value, String modeName) {
        this.type = type;
        this.value = value;
        this.modeName = modeName;
    }
}
