package org.infusedpvp.features.types.adminitems;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import lombok.Getter;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.adminitems.data.AdminItem;
import org.infusedpvp.features.types.adminitems.data.AdminItemCategory;
import org.infusedpvp.features.types.adminitems.data.AdminItemFile;

@Getter
public class AdminItemFeature extends Feature {
    private AdminItemFile adminItemFile;
    private AdminItemManager manager;

    public AdminItemFeature() {
        super("AdminItems", "&c&lAdmin Items &8➼ &7");
    }

    public void onEnable() {
        ConfigurationSerialization.registerClass(AdminItem.class, "AdminItem");
        this.adminItemFile = new AdminItemFile();
        this.manager = new AdminItemManager(this);

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(AdminItem.class, command -> {
            String arg = command.popFirstArg();
            AdminItem adminItem = this.manager.getItems().get(arg.toLowerCase());

            if (adminItem != null) return adminItem;
            throw new InvalidCommandArgument(prefix("&cThe admin item '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("adminitems", command -> new ArrayList(this.manager.getItems().keySet()));
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(AdminItemCategory.class, command -> {
            String arg = command.popFirstArg();
            AdminItemCategory adminItemCategory = AdminItemCategory.getByName(arg);

            if (adminItemCategory != null) return adminItemCategory;
            throw new InvalidCommandArgument(prefix("&cThe admin item category '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("adminItemCategory", c -> Arrays.stream(AdminItemCategory.values()).map(Enum::name).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new AdminItemCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new AdminItemsCommand(this));

        this.manager.load();
    }
}


