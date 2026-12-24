package org.infusedpvp.features.types.gifts;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.gifts.command.GiftCommand;
import org.infusedpvp.features.types.gifts.command.GiftsCommand;

public class GiftFeature extends Feature {
    public GiftFeature() {
        super("Gifts", "&b&lGifts &8➼ &7");
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GiftCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GiftsCommand());
    }

    public void onDisable() {
    }
}


