package org.infusedpvp.features.types.tags;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.tags.data.ChatTag;
import org.infusedpvp.features.types.tags.listener.ChatTagListener;

public class ChatTagsFeature extends Feature {
    private ChatTagManager manager;

    private ChatTagFile file;

    public ChatTagManager getManager() {
        return this.manager;
    }

    public ChatTagFile getFile() {
        return this.file;
    }

    public ChatTagsFeature() {
        super("ChatTags", "&b&lTags &8➼ &7");
    }

    public void onEnable() {
        this.file = new ChatTagFile();
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(ChatTag.class, c -> {
            String arg = c.popFirstArg();
            ChatTag tag = this.manager.getByName(arg);
            if (tag != null)
                return tag;
            throw new InvalidCommandArgument(prefix("&cThe chat tag '{0}' does not exist.", arg));
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("chattags", c -> this.manager.getRegisteredChatTags().stream().map(ChatTag::getInternalName).collect(Collectors.toList()));
        this.manager = new ChatTagManager(this);
        this.manager.load();
        registerListener(new ChatTagListener(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ChatTagCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ChatTagsCommand(this));
    }

    public void onDisable() {
    }
}


 