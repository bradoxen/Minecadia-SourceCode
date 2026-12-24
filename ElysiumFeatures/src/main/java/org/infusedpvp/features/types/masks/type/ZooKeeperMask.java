package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class ZooKeeperMask extends Mask {
    public ZooKeeperMask() {
        super("Zoo_Keeper", ChatColor.YELLOW);
    }

    public String getOrigin() {
        return "PETA";
    }

    public String getDescription() {
        return "\"This mask has the ability to overpower other players' collar powers.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGI5MTVmZDc1ODY2NjliODQ4MzJkOTNiZWM3OGNjMzk1ODgzYmQzZWE2MjVlYzk1ZTEzYTg5MWZjOGJiZTgyIn19fQ==";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("25% chance to negate Pet Collars.");
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("zooKeeperMask"))
            player.setMetadata("zooKeeperMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), Boolean.TRUE));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("zooKeeperMask", FeaturesPlugin.getInstance());
    }
}


 