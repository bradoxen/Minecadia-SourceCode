package org.infusedpvp.features.types.perk;

import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.perk.data.PerkType;
import org.infusedpvp.features.types.perk.data.RankType;

public class PerkFeature extends Feature {
    public PerkFeature() {
        super("Perk_Items", "&f&lPerks &8➼ &7");
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(PerkType.class, c -> {
            String arg = c.popFirstArg();
            PerkType perk = PerkType.getByName(arg);
            if (perk != null)
                return perk;
            throw new InvalidCommandArgument(prefix("&cThe perk '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(RankType.class, c -> {
            String arg = c.popFirstArg();
            RankType rank = getRank(arg);
            if (rank != null)
                return rank;
            throw new InvalidCommandArgument(prefix("&cThe rank '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerStaticCompletion("perks", Arrays.stream(PerkType.values()).map(PerkType::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerStaticCompletion("ranks", Arrays.stream(RankType.values()).map(RankType::getInternalName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new PerkCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new RankCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new RanksCommand());
        registerListener(new PerkListener(this));
    }

    public PerkType getPerk(String name) {
        return Arrays.stream(PerkType.values()).filter(perk -> perk.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public RankType getRank(String name) {
        return Arrays.stream(RankType.values()).filter(perk -> perk.getInternalName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public String prefixRank(String string, Object... arguments) {
        return StringUtil.color("&b&lRanks &8➼ &7") + StringUtil.colorFormat(string, arguments);
    }
}


 