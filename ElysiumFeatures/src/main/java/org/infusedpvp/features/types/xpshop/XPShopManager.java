package org.infusedpvp.features.types.xpshop;

import com.earth2me.essentials.craftbukkit.SetExpFix;

import java.text.DecimalFormat;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.xpshop.data.XPShopCategory;
import org.infusedpvp.lootmanager.struct.Reward;

public class XPShopManager {
    private final XPShopFeature feature;

    private final DecimalFormat format;

    public XPShopFeature getFeature() {
        return this.feature;
    }

    public DecimalFormat getFormat() {
        return this.format;
    }

    public XPShopManager(XPShopFeature feature) {
        this.feature = feature;
        this.format = new DecimalFormat("#,###");
    }

    public void assembleMainMenu(Player viewer) {
        ChestMenu menu = new ChestMenu("XP Shop", 1);
        for (XPShopCategory category : XPShopCategory.values())
            menu.setButton(category.getSlot(), new Button(category.assembleDisplayStack(), (player, clickInformation) ->
                    assembleMenuForCategory(category, viewer)));
        menu.buildInventory();
        menu.show(viewer);
    }

    public void assembleMenuForCategory(XPShopCategory category, Player viewer) {
        PaginatedMenu menu = new PaginatedMenu(category.getDisplayName() + "&7", (category == XPShopCategory.XPSHOP_MISCELLANEOUS) ? 6 : 3, (category == XPShopCategory.XPSHOP_MISCELLANEOUS) ? 28 : 7);
        menu.fillSides(Button.PLACEHOLDER);
        for (Reward item : XPShopCategory.getItems(category)) {
            menu.addButton(new Button(new ItemBuilder(item.getItemStack()).lore("", "&d&lCOST &f" + this.format.format(item.getCost()) + " XP", ""), (player, clickInformation) -> {
                if (item.getCost() > SetExpFix.getTotalExperience(player)) {
                    player.sendMessage(FeatureManager.getInstance().getByClass(XPShopFeature.class).prefix("You need &c" + this.format.format(item.getCost()) + " XP &7to buy this item. (" + this.format.format((item.getCost() - SetExpFix.getTotalExperience(player))) + " &7XP needed)"));
                    return;
                }
                SetExpFix.setTotalExperience(player, SetExpFix.getTotalExperience(player) - item.getCost());
                player.sendMessage(this.feature.prefix("You have successfully purchased {0} &7from the xp shop.", ItemNames.lookup(item.getItemStack())));
                item.handleGive(player);
                PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F);
            }));
        }
        menu.setButton((category == XPShopCategory.XPSHOP_MISCELLANEOUS) ? 49 : 22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Right-Click to", "&7go back."), (player, clickInformation) ->
                assembleMainMenu(player)));
        menu.buildInventory();
        menu.show(viewer);
    }
}


