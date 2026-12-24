package org.infusedpvp.features.types.partneritems;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class PartnerItemFeature extends Feature {
    private final PartnerItemManager manager;

    public PartnerItemManager getManager() {
        return this.manager;
    }

    public PartnerItemFeature() {
        super("Partner Items", "&5&lPartner Items &8➼ &7");
        this.manager = new PartnerItemManager();
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(PartnerItem.class, c -> {
            String arg = c.popFirstArg();
            PartnerItem partnerItem = this.manager.getPartnerItems().get(arg.toLowerCase());

            if (partnerItem != null)
                return partnerItem;

            throw new InvalidCommandArgument(prefix("&cThe partner item '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("partneritems", c -> this.manager.getPartnerItems().values().stream().map(partnerItem -> partnerItem.name).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new PartnerItemCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new PartnerItemsCommand(this));

        registerListener(new PartnerItemsListener(this));
    }
}


 