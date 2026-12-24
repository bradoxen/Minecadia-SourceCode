package org.infusedpvp.features.types.noties.data;

import com.earth2me.essentials.UserData;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class NotificationMap extends HashMap<NotificationType, Boolean> {
    private final UserData userData;

    public NotificationMap(Player player) {
        this.userData = FeaturesPlugin.getInstance().getEssentials().getUser(player);
    }

    public void load() {
        if (this.userData.getConfig().contains("info.noties")) {
            Object noties = this.userData.getConfig().get("info.noties");
            if (noties instanceof ConfigurationSection) {
                Map<String, Object> info = ((ConfigurationSection) noties).getValues(true);
                info.forEach((string, object) -> {
                    try {
                        put(NotificationType.valueOf(string), (Boolean) object);
                    } catch (IllegalArgumentException e) {
                    }
                });
            } else if (noties instanceof Map) {
                Map<String, Object> info = (Map<String, Object>) noties;
                info.forEach((string, object) -> {
                    try {
                        put(NotificationType.valueOf(string), (Boolean) object);
                    } catch (IllegalArgumentException e) {
                    }
                });
            }
        }
    }

    public void save() {
        if (!isEmpty()) {
            this.userData.getConfig().set("info.noties", entrySet().stream().collect(Collectors.toMap(entry -> entry.getKey().name(), Map.Entry::getValue)));
            this.userData.save();
        }
    }

    public boolean isDisabled(NotificationType type) {
        Boolean value = get(type);
        return (value != null && value);
    }

    public Menu getMenu() {
        ChestMenu chestMenu = new ChestMenu("Select a Type", 5);
        chestMenu.fillSides(Button.PLACEHOLDER);
        for (NotificationType type : NotificationType.values()) {
            chestMenu.addButton(new Button(() -> {
                ItemBuilder builder = new ItemBuilder(type.getDisplayStack()).name(type.getDisplayName()).lore(StringUtil.formatLore(type.getDescription()));
                if (isDisabled(type)) {
                    builder.lore(" ", "&7You &c&lWILL NOT &7receive these notifications.", "");
                } else {
                    builder.lore(" ", "&7You &a&lWILL &7receive these notifications.", "");
                }
                return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
            }, (player, information) -> {
                if (isDisabled(type)) {
                    remove(type);
                    player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                } else {
                    put(type, true);
                    player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                }
                chestMenu.buildInventory(player);
            }));
        }
        chestMenu.buildInventory();
        return chestMenu;
    }
}


