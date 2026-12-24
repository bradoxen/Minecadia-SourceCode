package org.infusedpvp.factionextras.feature.genbucket.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import lombok.Getter;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.genbucket.GenBucketFeature;
import org.infusedpvp.factionextras.feature.genbucket.struct.GenbucketType;
import org.infusedpvp.factionextras.feature.infinitebucket.InfiniteBucketFeature;
import org.infusedpvp.factionextras.feature.infinitebucket.manager.InfiniteBucketManager;
import org.infusedpvp.factionextras.feature.infinitebucket.struct.InfiniteBucketType;
import org.infusedpvp.factionextras.feature.regenbucket.RegenBucketFeature;
import org.infusedpvp.features.FeaturesPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Getter
public class GenBucketManager {

    private final GenBucketFeature feature;
    private final ChestMenu menu;
    private final Map<Chunk, Cooldown> explosions;


    public GenBucketManager(GenBucketFeature feature) {
        this.feature = feature;
        this.menu = new ChestMenu("Select a Genbucket Type", 4);
        explosions = new HashMap<>();
        setupMenu();
    }

    public ItemStack getGenBucketItem(GenbucketType type) {
        ItemBuilder builder = new ItemBuilder(type.getDisplayMaterial()).name("&8» &6&lGen Block &8«");
        if (type == GenbucketType.UNKNOWN) {
            builder.lore("", "&fLeft click me to set the", "&ftype of this Gen Block.", "");
        } else {
            builder.lore("", "&7Type: " + type.getFriendlyName(), "&7Price per placement:", "&a$" + StringUtil.formatMoneySymbol(type.getPrice()), "");
        }
        builder.lore("&c&lNOTE", "&7These can only be used inside", "&7of your own territory.", "");
        NBTItem item = new NBTItem(builder);
        item.setBoolean("genbucket", true);
        item.setString("genbucketType", type.getInternalName());
        return item.getItem();
    }

    public void setupMenu() {
        menu.fillSides(Button.PLACEHOLDER);

        menu.setButton(14, new Button(FeaturesPlugin.getInstance().getFeatureManager().getByClass(InfiniteBucketFeature.class).getManager().getInfiniteBucketItem(InfiniteBucketType.UNKNOWN), (player, clickInformation) -> {
            player.closeInventory();
            player.setItemInHand(FeaturesPlugin.getInstance().getFeatureManager().getByClass(InfiniteBucketFeature.class).getManager().getInfiniteBucketItem(InfiniteBucketType.UNKNOWN));
            player.updateInventory();
        }));

        menu.setButton(12, new Button(FeaturesPlugin.getInstance().getFeatureManager().getByClass(RegenBucketFeature.class).getRegenBucket(), (player, clickInformation) -> {
            player.closeInventory();

            ItemStack item = FeaturesPlugin.getInstance().getFeatureManager().getByClass(RegenBucketFeature.class).getRegenBucket();
            item.setAmount(64);

            player.setItemInHand(item);
            player.updateInventory();
        }));

        for (GenbucketType type : GenbucketType.values()) {
            if (type.getSlot() == -1) {
                continue;
            }
            menu.setButton(type.getSlot(), new Button(new ItemBuilder(type.getMaterial()).name(type.getFriendlyName()).lore("", "&7This GenBucket automatically", "&7places " + getGenbucketMaterialFriendlyName(type) + "&7 in a " + (type.getInternalName().contains("Horizontal") ? "horizontal" : "vertical") + " direction.", "", "&7Price per placement:", "&a$" + StringUtil.formatMoneySymbol(type.getPrice()), ""), (player, clickInformation) -> {
                player.closeInventory();

                ItemStack item = getGenBucketItem(type);
                item.setAmount(64);
                player.setItemInHand(getGenBucketItem(type));
                player.updateInventory();
                player.sendMessage(feature.prefix("You have chosen type: {0}&7.", type.getFriendlyName()));
            }));

        }
        menu.buildInventory();
    }

    public GenbucketType fromName(String name) {
        return Arrays.stream(GenbucketType.values()).filter(type -> type.getInternalName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public String getGenbucketMaterialFriendlyName(GenbucketType type) {
        if (type.getInternalName().contains("Cobblestone"))
            return "&aCobblestone";
        if (type.getInternalName().contains("Sand"))
            return "&eSand";
        if (type.getInternalName().contains("Obsidian"))
            return "&5Obsidian";
        if (type.getInternalName().contains("Netherrack"))
            return "&cNetherrack";
        return null;
    }

    public boolean isHorizontal(GenbucketType type) {
        return type.getInternalName().contains("Horizontal");
    }


}
