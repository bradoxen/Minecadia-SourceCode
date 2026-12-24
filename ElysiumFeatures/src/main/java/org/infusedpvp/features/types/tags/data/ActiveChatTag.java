package org.infusedpvp.features.types.tags.data;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.tags.ChatTagsFeature;

public class ActiveChatTag {
    private UUID uuid;
    private ChatTag tag;

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }
    public void setTag(ChatTag tag) {
        this.tag = tag;
    }

    public UUID getUuid() {
        return this.uuid;
    }
    public ChatTag getTag() {
        return this.tag;
    }

    public ActiveChatTag(Player player, ChatTag tag) {
        this.uuid = player.getUniqueId();
        this.tag = tag;

        FeatureManager.getInstance().getByClass(ChatTagsFeature.class).getManager().getActiveChatTags().add(this);
        FeaturesPlugin.getInstance().getEssentials().getUser(player).getConfig().set("chattag.activetag", tag.getInternalName());
    }

    public void remove() {
        FeaturesPlugin.getInstance().getEssentials().getUser(Bukkit.getPlayer(this.uuid)).getConfig().set("chattag.activetag", null);
    }
}


