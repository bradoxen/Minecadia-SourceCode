package org.infusedpvp.features.types.xpshop;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.entity.Player;

@CommandAlias("xpshop")
public class XPShopCommand extends BaseCommand {
    private final XPShopFeature feature;

    public XPShopCommand(XPShopFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onXPShop(Player player) {
        this.feature.getManager().assembleMainMenu(player);
    }
}


