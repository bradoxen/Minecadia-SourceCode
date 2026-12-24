package org.infusedpvp.features.types.tags.listener;


import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.tags.ChatTagsFeature;
import org.infusedpvp.features.types.tags.data.ChatTag;

public class ChatTagListener implements Listener {
    private final ChatTagsFeature feature;

    public ChatTagListener(ChatTagsFeature chatTagsFeature) {
        super();
        this.feature = chatTagsFeature;
    }

    @EventHandler
    public void onPlayerClickEvent(PlayerInteractEvent playerInteractEvent) {
        ItemStack itemStack = playerInteractEvent.getItem();
        Player player = playerInteractEvent.getPlayer();

        if (itemStack == null || itemStack.getType().equals(Material.AIR)) {
            return;
        }

        ChatTag chatTag = this.feature.getManager().getFromItemStack(itemStack);

        if (chatTag == null) {
            return;
        }

        chatTag.redeem(player);
    }
}
