package org.infusedpvp.features.types.goldenknife;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.antidupe.AntiDupeFeature;
import org.infusedpvp.features.utils.DateUtil;

public class GoldenKnifeFeature extends Feature {
    private final String goldenKnifeDisplay;

    public String getGoldenKnifeDisplay() {
        return this.goldenKnifeDisplay;
    }

    public GoldenKnifeFeature() {
        super("GoldenKnife", "&6&lGolden Knife &8➼ &7");
        this.goldenKnifeDisplay = StringUtil.color("&8» &6&lThe Golden Knife &8«");
        registerListener(new GoldenKnifeListener(this, FeatureManager.getInstance().getByClass(AntiDupeFeature.class)));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GoldenKnifeCommand(this));
    }

    public ItemStack getGoldenKnife(boolean addExpire) {
        if (addExpire) {
            long expiryTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3L);
            NBTItem nBTItem = new NBTItem(new ItemBuilder(Material.GOLD_SWORD)
                    .name(this.goldenKnifeDisplay)
                    .durability(31)
                    .amount(1)
                    .lore("", "&fVanquish the soul of anything that", "&fyou strike, in exchange for this", "&fdivine blade", "", "&7Expires: " +

                            DateUtil.formatMillisToDate(expiryTime), "", "&7&oUnrepairable", "")

                    .enchantment(Enchantment.DAMAGE_ALL, 1000));
            nBTItem.setBoolean("knife", true);
            nBTItem.setLong("expiryDate", expiryTime);
            nBTItem.setString("antiDupeUUID", String.valueOf(UUID.randomUUID()));
            return nBTItem.getItem();
        }
        NBTItem item = new NBTItem(new ItemBuilder(Material.GOLD_SWORD)
                .name(this.goldenKnifeDisplay)
                .durability(31)
                .amount(1)
                .lore("", "&fVanquish the soul of anything that", "&fyou strike, in exchange for this", "&fdivine blade", "", "&7&oUnrepairable", "")

                .enchantment(Enchantment.DAMAGE_ALL, 1000));
        item.setBoolean("knife", true);
        return item.getItem();
    }
}


 