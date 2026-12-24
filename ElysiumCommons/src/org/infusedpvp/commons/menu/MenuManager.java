
package org.infusedpvp.commons.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class MenuManager implements Listener {
    public static final Map<UUID, Menu> openMenus = new HashMap();
    private final JavaPlugin plugin;

    public MenuManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public static int getSizeFor(int items) {
        int size = items / 9;
        int var10000;
        if (size % 9 > 0) {
            ++size;
            var10000 = size;
        } else {
            var10000 = size;
        }

        return var10000;
    }

    public void loadAll() {
        RunnableBuilder.forPlugin(this.plugin).with(() -> {
            openMenus.values().stream().filter(Menu::isRefresh).forEach(Menu::buildInventory);
        }).runSyncTimer(20L, 20L);
    }

    @EventHandler(
            priority = EventPriority.LOW
    )
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        openMenus.remove(player.getUniqueId());
    }

    @EventHandler(
            priority = EventPriority.NORMAL
    )
    public void onClose(InventoryCloseEvent event) {
        Player player = (Player)event.getPlayer();
        Menu menu = (Menu)openMenus.remove(player.getUniqueId());
        if (menu != null) {
            RunnableBuilder.forPlugin(this.plugin).with(() -> {
                menu.getCloseCallback().ifPresent((closeCallback) -> {
                    closeCallback.onClose(menu, player);
                });
            }).runSync();
        }
    }

    @EventHandler(
            ignoreCancelled = true,
            priority = EventPriority.LOW
    )
    public void onClick(InventoryClickEvent event) {
        Player player = (Player)event.getWhoClicked();
        if (player.getOpenInventory().getTopInventory() != null && player.getOpenInventory().getTopInventory().getHolder() instanceof org.infusedpvp.commons.menu.MenuHolder) {
            Menu menu = (Menu)openMenus.get(player.getUniqueId());
            if (menu != null) {
                event.setCancelled(true);
                if (event.getSlot() == event.getRawSlot()) {
                    Optional<Button> menuButton = menu.getButton(event.getRawSlot());
                    if (menuButton.isPresent()) {
                        Button button = (Button)menuButton.get();
                        button.getCallback().ifPresent((callback) -> {
                            callback.onClick(player, new ClickInformation(menu, button, event.getClick()));
                        });
                        if (button.isUpdate()) {
                            menu.show(player);
                        }

                        event.setCancelled(!button.isMovable());
                    }
                }
            }
        }
    }
}
