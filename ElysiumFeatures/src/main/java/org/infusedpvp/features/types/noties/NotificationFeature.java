package org.infusedpvp.features.types.noties;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.noties.data.NotificationMap;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class NotificationFeature extends Feature {
    private final Map<UUID, NotificationMap> noties;

    public Map<UUID, NotificationMap> getNoties() {
        return this.noties;
    }

    public NotificationFeature() {
        super("Notifications", "&b&lNotifications &8➼ &7");
        this.noties = new HashMap<>();
    }

    public void onEnable() {
        registerListener(new NotificationListener(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new NotificationCommand(this));
    }

    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            NotificationMap notificationMap = this.noties.remove(player.getUniqueId());
            if (notificationMap != null)
                notificationMap.save();
        }
    }

    public boolean isDisabledFor(Player player, NotificationType notificationType) {
        NotificationMap notificationMap = this.noties.get(player.getUniqueId());
        return (notificationMap != null && notificationMap.isDisabled(notificationType));
    }

    public void performIfEnabled(NotificationType type, Consumer<Player> consumer) {
        Bukkit.getOnlinePlayers().stream().filter(player -> !isDisabledFor(player, type)).forEach(consumer);
    }

    protected NotificationMap getMapFor(Player player) {
        return this.noties.computeIfAbsent(player.getUniqueId(), id -> new NotificationMap(player));
    }
}


