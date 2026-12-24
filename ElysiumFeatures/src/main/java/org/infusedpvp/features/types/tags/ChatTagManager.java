package org.infusedpvp.features.types.tags;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.tags.data.ActiveChatTag;
import org.infusedpvp.features.types.tags.data.ChatTag;

public class ChatTagManager {
    private final Set<ChatTag> registeredChatTags;

    private final Set<ActiveChatTag> activeChatTags;

    private final ChatTagsFeature feature;

    public Set<ChatTag> getRegisteredChatTags() {
        return this.registeredChatTags;
    }

    public Set<ActiveChatTag> getActiveChatTags() {
        return this.activeChatTags;
    }

    public ChatTagsFeature getFeature() {
        return this.feature;
    }

    public ChatTagManager(ChatTagsFeature feature) {
        this.registeredChatTags = new HashSet<>();
        this.activeChatTags = new HashSet<>();
        this.feature = feature;
    }

    public ChatTag getByName(String name) {
        return this.registeredChatTags.stream().filter(chatTag -> chatTag.getInternalName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public boolean isActiveTag(Player player, ChatTag tag) {
        return this.activeChatTags.stream().anyMatch(activeChatTag -> (activeChatTag.getTag() == tag && activeChatTag.getUuid() == player.getUniqueId()));
    }

    public ActiveChatTag getActiveChatTag(Player player) {
        return this.activeChatTags.stream().filter(activeChatTag -> (activeChatTag.getUuid() == player.getUniqueId())).findFirst().orElse(null);
    }

    public boolean hasActiveTag(Player player) {
        return this.activeChatTags.stream().anyMatch(activeChatTag -> (activeChatTag.getUuid() == player.getUniqueId()));
    }

    public void removeActiveChatTag(Player player) {
        if (!hasActiveTag(player))
            return;
        ActiveChatTag tag = getActiveChatTag(player);
        this.activeChatTags.remove(tag);
    }

    public ActiveChatTag getEquippedChatTag(Player player) {
        if (!hasActiveTag(player))
            return null;
        return getActiveChatTag(player);
    }

    public boolean isInternalNameBlacklisted(String name) {
        return (getByName(name) != null);
    }

    public ChatTag getFromItemStack(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().equals(Material.AIR))
            return null;

        NBTItem item = new NBTItem(itemStack);

        if (!item.hasKey("chatTag"))
            return null;

        return getByName(item.getString("chatTag"));
    }

    public Set<ChatTag> getAllChatTags(Player player) {
        Set<ChatTag> tags = new HashSet<>();

        for (ChatTag tag : this.registeredChatTags) {
            if (tag.canUse(player))
                tags.add(tag);
        }

        return tags;
    }

    public void addToConfig(ChatTag tag) {
        YamlConfiguration configuration = (this.feature.getFile()).config;
        configuration.createSection(tag.getInternalName());
        configuration.set(tag.getInternalName() + ".displayName", tag.getDisplayName());
        configuration.set(tag.getInternalName() + ".lore", tag.getLore());

        try {
            configuration.save(this.feature.getFile().getFile());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeFromConfig(ChatTag tag) {
        YamlConfiguration configuration = (this.feature.getFile()).config;
        configuration.set(tag.getInternalName(), null);
        try {
            configuration.save(this.feature.getFile().getFile());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void load() {
        ChatTagFile file = this.feature.getFile();
        if (file.getConfig().getKeys(false).isEmpty())
            return;
        for (String s : file.getConfig().getKeys(false)) {
            System.out.println(s);
            String displayName = file.getConfig().getString(s + ".displayName");
            String lore = file.getConfig().getString(s + ".lore");
            ChatTag tag = new ChatTag(s, displayName);
            tag.setLore(lore);
            this.registeredChatTags.add(tag);
        }
    }
}


