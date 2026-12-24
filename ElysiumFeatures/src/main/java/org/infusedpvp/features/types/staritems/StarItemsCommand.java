package org.infusedpvp.features.types.staritems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;
import org.infusedpvp.features.types.goldenknife.GoldenKnifeFeature;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

@CommandAlias("staritems")
public class StarItemsCommand extends BaseCommand {
    private final StarItemFeature feature;

    private ChestMenu menu;

    public StarItemsCommand(StarItemFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(Player player) {
        if (this.menu == null)
            buildMenu();
        this.menu.show(player);
    }

    public void buildMenu() {
        this.menu = new ChestMenu("All Available Star Items", 3);
        for (StarItem item : this.feature.getManager().getCurrentItems()) {
            if (item instanceof org.infusedpvp.features.types.staritems.data.impl.helmet.FounderStarItem || item instanceof org.infusedpvp.features.types.staritems.data.impl.weapon.FounderCrystalStarItem)
                continue;
            this.menu.addButton(new Button(item.getStarItemAsItem(), (player, clickInformation) -> {
                if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                    player.getInventory().addItem(item.getStarItemAsItem());
            }));
        }
        this.menu.addButton(new Button(FeatureManager.getInstance().getByClass(ClickItemFeature.class).getByName("mystery_diamond_hook").createItem(), (player, clickInformation) -> {
            if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(FeatureManager.getInstance().getByClass(ClickItemFeature.class).getByName("mystery_diamond_hook").createItem());
        }));
        this.menu.addButton(new Button(FeatureManager.getInstance().getByClass(GoldenKnifeFeature.class).getGoldenKnife(false), (player, clickInformation) -> {
            if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(FeatureManager.getInstance().getByClass(GoldenKnifeFeature.class).getGoldenKnife(true));
        }));
        this.menu.addButton(new Button(FeatureManager.getInstance().getByClass(PartnerItemFeature.class).getManager().getByName("Grappler").getItem(), (player, clickInformation) -> {
            if (player.isOp() && clickInformation.getClickType() == ClickType.SHIFT_RIGHT)
                player.getInventory().addItem(FeatureManager.getInstance().getByClass(PartnerItemFeature.class).getManager().getByName("Grappler").getItem());
        }));
        this.menu.buildInventory();
    }
}


 