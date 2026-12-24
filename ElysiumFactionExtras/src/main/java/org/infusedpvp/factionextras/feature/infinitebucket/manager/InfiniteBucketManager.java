package org.infusedpvp.factionextras.feature.infinitebucket.manager;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.infinitebucket.InfiniteBucketFeature;
import org.infusedpvp.factionextras.feature.infinitebucket.struct.InfiniteBucketType;

import java.util.Arrays;

@Getter
public class InfiniteBucketManager {

    private final InfiniteBucketFeature feature;
    private final ChestMenu menu;

    public InfiniteBucketManager(InfiniteBucketFeature feature) {
        this.feature = feature;
        this.menu = new ChestMenu("Choose Your Infinite Bucket", 3);
        setupMenu();
    }

    public ItemStack getInfiniteBucketItem(InfiniteBucketType type) {
        ItemBuilder builder = new ItemBuilder(type.getMaterial()).name("&8» &9&lInfinite Bucket &8«");
        if (type == InfiniteBucketType.UNKNOWN) {
            builder.lore("", "&fLeft click me to set the", "&ftype of this Infinite Bucket.", "");
        } else {
            builder.lore("", "&7Type: " + type.getFriendlyName(), "&7Price per placement:", "&a$" + StringUtil.formatMoneySymbol(type.getPrice()), "");
        }
        builder.lore("&c&lNOTE", "&7Nothing to note.", "&7Simply infinite.", "");
        NBTItem item = new NBTItem(builder);
        item.setBoolean("infinitebucket", true);
        item.setString("infiniteType", type.getInternalName());
        return item.getItem();
    }

    public InfiniteBucketType fromName(String name) {
        return Arrays.stream(InfiniteBucketType.values()).filter(type -> type.getInternalName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public void setupMenu() {
        menu.fillSides(Button.PLACEHOLDER);
        for (InfiniteBucketType type : InfiniteBucketType.values()) {
            if (type.getSlot() == -1) {
                continue;
            }
            menu.setButton(type.getSlot(), new Button(new ItemBuilder(type.getMaterial()).name(type.getFriendlyName()).lore("", "&fThis Infinite Bucket never", "&fruns out of " + type.getInternalName() + "&f.", "", "&7Price per placement:", "&a$" + StringUtil.formatMoneySymbol(type.getPrice()), ""), (player, clickInformation) -> {
                player.closeInventory();
                player.setItemInHand(getInfiniteBucketItem(type));
                player.updateInventory();
                player.sendMessage(feature.prefix("You have chosen type: {0}&7.", type.getFriendlyName()));
            }));
        }
        menu.buildInventory();
    }

    public Material getInfiniteBucketMaterial(InfiniteBucketType type) {
        if (type.getInternalName().equalsIgnoreCase("Infinite_Water")) {
            return Material.WATER;
        }
        if (type.getInternalName().contains("Infinite_Lava")) {
            return Material.LAVA;
        }
        return null;
    }
}
