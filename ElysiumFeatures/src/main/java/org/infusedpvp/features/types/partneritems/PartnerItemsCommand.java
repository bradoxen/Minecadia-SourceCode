package org.infusedpvp.features.types.partneritems;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Player;

@CommandAlias("partneritems")
public class PartnerItemsCommand extends BaseCommand {
    private final PartnerItemFeature partnerItemFeature;

    @ConstructorProperties({"partnerItemFeature"})
    public PartnerItemsCommand(PartnerItemFeature partnerItemFeature) {
        this.partnerItemFeature = partnerItemFeature;
    }

    @Default
    public void onPartnerItems(Player player) {
        this.partnerItemFeature.getManager().getMenu().show(player);
    }
}


