
package org.infusedpvp.commons.utils.inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.opener.ChestInventoryOpener;
import org.infusedpvp.commons.utils.inventory.opener.InventoryOpener;
import org.infusedpvp.commons.utils.inventory.opener.SpecialInventoryOpener;

public class InventoryManager {
    private final JavaPlugin plugin;
    private final PluginManager pluginManager;
    private final Map<Player, SmartInventory> inventories;
    private final Map<Player, InventoryContents> contents;
    private final List<InventoryOpener> defaultOpeners;
    private final List<InventoryOpener> openers;

    public InventoryManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.pluginManager = Bukkit.getPluginManager();
        this.inventories = new HashMap();
        this.contents = new HashMap();
        this.defaultOpeners = Arrays.asList(new ChestInventoryOpener(), new SpecialInventoryOpener());
        this.openers = new ArrayList();
    }

    public void init() {
        this.pluginManager.registerEvents(new InvListener(), this.plugin);
        (new InvTask()).runTaskTimer(this.plugin, 1L, 1L);
    }

    public Optional<InventoryOpener> findOpener(InventoryType type) {
        Optional<InventoryOpener> opInv = this.openers.stream().filter((opener) -> {
            return opener.supports(type);
        }).findAny();
        if (!opInv.isPresent()) {
            opInv = this.defaultOpeners.stream().filter((opener) -> {
                return opener.supports(type);
            }).findAny();
        }

        return opInv;
    }

    public void registerOpeners(InventoryOpener... openers) {
        this.openers.addAll(Arrays.asList(openers));
    }

    public List<Player> getOpenedPlayers(SmartInventory inv) {
        List<Player> list = new ArrayList();
        this.inventories.forEach((player, playerInv) -> {
            if (inv.equals(playerInv)) {
                list.add(player);
            }

        });
        return list;
    }

    public Optional<SmartInventory> getInventory(Player p) {
        return Optional.ofNullable(this.inventories.get(p));
    }

    protected void setInventory(Player p, SmartInventory inv) {
        if (inv == null) {
            this.inventories.remove(p);
        } else {
            this.inventories.put(p, inv);
        }

    }

    public Optional<InventoryContents> getContents(Player p) {
        return Optional.ofNullable(this.contents.get(p));
    }

    protected void setContents(Player p, InventoryContents contents) {
        if (contents == null) {
            this.contents.remove(p);
        } else {
            this.contents.put(p, contents);
        }

    }

    class InvTask extends BukkitRunnable {
        InvTask() {
        }

        public void run() {
            (new HashMap(InventoryManager.this.inventories)).forEach((player, inv) -> {
                inv.getProvider().update(player, (InventoryContents)InventoryManager.this.contents.get(player));
            });
        }
    }

    class InvListener implements Listener {
        InvListener() {
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onInventoryClick(InventoryClickEvent e) {
            Player p = (Player)e.getWhoClicked();
            if (InventoryManager.this.inventories.containsKey(p)) {
                SmartInventory inv = (SmartInventory)InventoryManager.this.inventories.get(p);
                if (!inv.isClickable()) {
                    e.setCancelled(true);
                }

                if (!inv.isClickable() && (e.getAction() == InventoryAction.COLLECT_TO_CURSOR || e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY || e.getAction() == InventoryAction.NOTHING)) {
                    e.setCancelled(true);
                } else {
                    if (inv.isListenForPlayerInventoryClick() || e.getClickedInventory() == p.getOpenInventory().getTopInventory()) {
                        if (!inv.isClickable()) {
                            e.setCancelled(true);
                        }

                        int row = e.getSlot() / 9;
                        int column = e.getSlot() % 9;
                        if (row < 0 || column < 0) {
                            return;
                        }

                        if (row >= inv.getRows() || column >= inv.getColumns()) {
                            return;
                        }

                        inv.getListeners().stream().filter((listener) -> {
                            return listener.getType() == InventoryClickEvent.class;
                        }).forEach((listener) -> {
                            listener.accept(e);
                        });
                        if (inv.isListenForPlayerInventoryClick() && e.getClickedInventory() != p.getOpenInventory().getTopInventory()) {
                            return;
                        }

                        ((InventoryContents)InventoryManager.this.contents.get(p)).get(row, column).ifPresent((item) -> {
                            item.run(e);
                        });
                    }

                }
            }
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onInventoryDrag(InventoryDragEvent e) {
            Player p = (Player)e.getWhoClicked();
            if (InventoryManager.this.inventories.containsKey(p)) {
                SmartInventory inv = (SmartInventory)InventoryManager.this.inventories.get(p);
                Iterator var4 = e.getRawSlots().iterator();

                while(var4.hasNext()) {
                    int slot = (Integer)var4.next();
                    if (slot < p.getOpenInventory().getTopInventory().getSize()) {
                        if (!inv.isClickable()) {
                            e.setCancelled(true);
                        }
                        break;
                    }
                }

                inv.getListeners().stream().filter((listener) -> {
                    return listener.getType() == InventoryDragEvent.class;
                }).forEach((listener) -> {
                    listener.accept(e);
                });
            }
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onInventoryOpen(InventoryOpenEvent e) {
            Player p = (Player)e.getPlayer();
            if (InventoryManager.this.inventories.containsKey(p)) {
                SmartInventory inv = (SmartInventory)InventoryManager.this.inventories.get(p);
                inv.getListeners().stream().filter((listener) -> {
                    return listener.getType() == InventoryOpenEvent.class;
                }).forEach((listener) -> {
                    listener.accept(e);
                });
            }
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onInventoryClose(InventoryCloseEvent e) {
            Player p = (Player)e.getPlayer();
            if (InventoryManager.this.inventories.containsKey(p)) {
                SmartInventory inv = (SmartInventory)InventoryManager.this.inventories.get(p);
                inv.getListeners().stream().filter((listener) -> {
                    return listener.getType() == InventoryCloseEvent.class;
                }).forEach((listener) -> {
                    listener.accept(e);
                });
                if (inv.isCloseable()) {
                    e.getInventory().clear();
                    InventoryManager.this.inventories.remove(p);
                    InventoryManager.this.contents.remove(p);
                } else {
                    Bukkit.getScheduler().runTask(InventoryManager.this.plugin, () -> {
                        p.openInventory(e.getInventory());
                    });
                }

            }
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onPlayerQuit(PlayerQuitEvent e) {
            Player p = e.getPlayer();
            if (InventoryManager.this.inventories.containsKey(p)) {
                SmartInventory inv = (SmartInventory)InventoryManager.this.inventories.get(p);
                inv.getListeners().stream().filter((listener) -> {
                    return listener.getType() == PlayerQuitEvent.class;
                }).forEach((listener) -> {
                    listener.accept(e);
                });
                InventoryManager.this.inventories.remove(p);
                InventoryManager.this.contents.remove(p);
            }
        }

        @EventHandler(
                priority = EventPriority.LOW
        )
        public void onPluginDisable(PluginDisableEvent e) {
            (new HashMap(InventoryManager.this.inventories)).forEach((player, inv) -> {
                inv.getListeners().stream().filter((listener) -> {
                    return listener.getType() == PluginDisableEvent.class;
                }).forEach((listener) -> {
                    listener.accept(e);
                });
                inv.close(player);
            });
            InventoryManager.this.inventories.clear();
            InventoryManager.this.contents.clear();
        }
    }
}
