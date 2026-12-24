package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class FlamingHallowStarItem extends StarItem {
    public FlamingHallowStarItem() {
        super("Flaming_Hallow");
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immunity to Freezes.", "Permanent Speed IV effect.");
    }

    public String getDisplayName() {
        return StringUtil.color("&6&lFlaming Hollow");
    }

    public String getLore() {
        return "Harness the power of this pumpkin become an unstoppable scarecrow.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemStack(Material.JACK_O_LANTERN);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("freezeImmunity", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        user.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3), true);
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("freezeImmunity", FeaturesPlugin.getInstance());
        user.removePotionEffect(PotionEffectType.SPEED);
    }
}


