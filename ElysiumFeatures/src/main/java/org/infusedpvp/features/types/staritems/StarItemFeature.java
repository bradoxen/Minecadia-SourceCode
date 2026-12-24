package org.infusedpvp.features.types.staritems;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import com.comphenix.protocol.ProtocolLibrary;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.types.staritems.items.MysteryStarItem;
import org.infusedpvp.features.types.staritems.listener.StarItemListener;
import org.infusedpvp.features.types.staritems.listener.StarItemVisualListener;
import org.infusedpvp.features.types.staritems.listener.WeaponVirtualization;
import org.infusedpvp.features.types.staritems.task.StarItemUpdateTask;

public class StarItemFeature extends Feature {
    private StarItemManager manager;

    public StarItemManager getManager() {
        return this.manager;
    }

    public StarItemFeature() {
        super("Star_Items", "&6&lStar Items &8➼ &7");
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(StarItem.class, c -> {
            String arg = c.popFirstArg();
            StarItem item = this.manager.getByName(arg);
            if (item != null)
                return item;
            throw new InvalidCommandArgument(prefix("&cThe star item '{0}' does not exist.", arg));
        });

        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("staritems", context -> this.manager.getCurrentItems().stream().map(StarItem::getName).collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new StarItemCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new StarItemsCommand(this));
        registerListener(new StarItemListener(this));

        ProtocolLibrary.getProtocolManager().addPacketListener(new StarItemVisualListener(this));
//        ProtocolLibrary.getProtocolManager().addPacketListener(new WeaponVirtualization(this));

        this.manager = new StarItemManager(this);
        this.manager.setup();

        FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryStarItem());
        RunnableBuilder.bind(new StarItemUpdateTask(this)).runAsyncTimer(0L, 20L);
    }
}


