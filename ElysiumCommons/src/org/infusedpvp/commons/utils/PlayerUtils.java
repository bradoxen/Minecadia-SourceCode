package org.infusedpvp.commons.utils;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;

public class PlayerUtils {
    public PlayerUtils() {
    }

    public static void messageStaff(String message) {
        Iterator var1 = Bukkit.getOnlinePlayers().iterator();

        while(var1.hasNext()) {
            Player all = (Player)var1.next();
            if (all.hasPermission("infused.admin")) {
                all.sendMessage(StringUtil.color(message));
            }
        }

    }

    public static void pushAwayEntity(LivingEntity center, Entity entity, double speed) {
        pushAwayEntity(center.getLocation(), entity, speed);
    }

    public static void sendMessage(Player player, String message) {
        player.sendMessage(StringUtil.color(message));
    }

    public static void sendMessage(Player player, List<String> message) {
        message.forEach((s) -> {
            player.sendMessage(StringUtil.color(s));
        });
    }

    public static void pushAwayEntity(Location center, Entity entity, double speed) {
        Vector unitVector = entity.getLocation().toVector().subtract(center.toVector());
        if (unitVector.length() != 0.0) {
            unitVector.normalize();
        }

        entity.setVelocity(unitVector.multiply(speed));
    }

    public static boolean isPlayerInventoryFull(Player player) {
        ItemStack[] var1 = player.getInventory().getContents();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            ItemStack item = var1[var3];
            if (item == null) {
                return false;
            }
        }

        return true;
    }

    public static int getItemsInventory(Player player) {
        int out = 0;
        ItemStack[] var2 = player.getInventory().getContents();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ItemStack item = var2[var4];
            if (item != null && item.getType() != Material.AIR) {
                out += item.getAmount();
            }
        }

        return out;
    }

    public static int getEmptySpace(Player player) {
        int count = 0;
        ItemStack[] var2 = player.getInventory().getContents();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ItemStack item = var2[var4];
            if (item == null) {
                ++count;
            }
        }

        return count;
    }

    public static void sendDelayedMessage(Player player, String message, int seconds) {
        RunnableBuilder.scheduler.runTaskLaterAsynchronously(CommonsPlugin.getInstance(), () -> {
            if (player.isOnline()) {
                sendMessage(player, message);
            }
        }, (long)seconds * 20L);
    }

    public static void sendDelayedMessage(Player player, List<String> message, int seconds) {
        RunnableBuilder.scheduler.runTaskLaterAsynchronously(CommonsPlugin.getInstance(), () -> {
            if (player.isOnline()) {
                sendMessage(player, message);
            }
        }, (long)seconds * 20L);
    }

    public static List<ItemStack> getContents(Player player) {
        List<ItemStack> contents = Lists.newArrayList();
        if (player.getItemOnCursor() != null && player.getItemOnCursor().getType() != Material.AIR) {
            contents.add(player.getItemOnCursor());
        }

        for(int i = 0; i < player.getInventory().getSize(); ++i) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null && item.getType() != Material.AIR) {
                contents.add(item);
            }
        }

        ItemStack[] var6 = player.getInventory().getArmorContents();
        int var7 = var6.length;

        for(int var4 = 0; var4 < var7; ++var4) {
            ItemStack item = var6[var4];
            if (item != null && item.getType() != Material.AIR) {
                contents.add(item);
            }
        }

        return contents;
    }

    public static List<ItemStack> getArmorContents(Player player) {
        List<ItemStack> contents = Lists.newArrayList();
        ItemStack[] var2 = player.getInventory().getArmorContents();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ItemStack item = var2[var4];
            if (item != null && item.getType() != Material.AIR) {
                contents.add(item);
            }
        }

        return contents;
    }

    public static List<ItemStack> getPlayerInventory(Player player) {
        List<ItemStack> contents = new ArrayList();
        ItemStack[] var2 = player.getInventory().getContents();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ItemStack items = var2[var4];
            if (items != null && items.getType() != Material.AIR) {
                contents.add(items);
            }
        }

        return contents;
    }

    public static void neutralizeKnockback(LivingEntity entity) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(CommonsPlugin.getInstance(), () -> {
            entity.setVelocity(new Vector(0, 0, 0));
        }, 1L);
    }

    public static boolean giveOrDropProtectedItem(Player player, ItemStack item, int protectionTimer) {
        if (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(new ItemStack[]{item});
            return true;
        } else {
            Item itemEntity = player.getWorld().dropItem(player.getLocation(), item);
            itemEntity.setMetadata("protectedItem", new FixedMetadataValue(CommonsPlugin.getInstance(), protectionTimer == -1 ? (long)protectionTimer : System.currentTimeMillis() + (long)protectionTimer * 1000L));
            itemEntity.setMetadata("protectedOwner", new FixedMetadataValue(CommonsPlugin.getInstance(), player.getUniqueId().toString()));
            playSound(player, Sound.CHICKEN_EGG_POP, 1.0F);
            player.sendMessage(StringUtil.color("&5&l(LOOT) &dProtected Items Dropped."));
            player.sendMessage(StringUtil.color("&7Since your inventory was full, your items were dropped."));
            return false;
        }
    }

    public static boolean giveOrDropProtectedItems(Player player, List<ItemStack> items, int protectionTimer) {
        Iterator var3;
        ItemStack item;
        if (player.getInventory().firstEmpty() == -1) {
            var3 = items.iterator();

            while(var3.hasNext()) {
                item = (ItemStack)var3.next();
                Item itemEntity = player.getWorld().dropItem(player.getLocation(), item);
                itemEntity.setMetadata("protectedItem", new FixedMetadataValue(CommonsPlugin.getInstance(), protectionTimer == -1 ? (long)protectionTimer : System.currentTimeMillis() + (long)protectionTimer * 1000L));
                itemEntity.setMetadata("protectedOwner", new FixedMetadataValue(CommonsPlugin.getInstance(), player.getUniqueId().toString()));
            }

            playSound(player, Sound.CHICKEN_EGG_POP, 1.0F);
            player.sendMessage(StringUtil.color("&5&l(LOOT) &dProtected Items Dropped."));
            player.sendMessage(StringUtil.color("&7Since your inventory was full, your items were dropped."));
            return false;
        } else {
            var3 = items.iterator();

            while(var3.hasNext()) {
                item = (ItemStack)var3.next();
                player.getInventory().addItem(new ItemStack[]{item});
            }

            return true;
        }
    }

    public static List<Player> getNearbyPlayers(Location loc, double rangex, double rangey, double rangez) {
        return (List)loc.getWorld().getNearbyEntities(loc, rangex, rangey, rangez).stream().filter((entity) -> {
            return entity instanceof Player;
        }).map((entity) -> {
            return (Player)entity;
        }).collect(Collectors.toList());
    }

    public static Set<Player> getNearbyPlayersSet(Location loc, double rangex, double rangey, double rangez) {
        return (Set)loc.getWorld().getNearbyEntities(loc, rangex, rangey, rangez).stream().filter((entity) -> {
            return entity instanceof Player;
        }).map((entity) -> {
            return (Player)entity;
        }).collect(Collectors.toSet());
    }

    public static void addItems(Player player, ItemStack... itemStacks) {
        Map<Integer, ItemStack> itemMap = player.getInventory().addItem(itemStacks);
        if (!itemMap.isEmpty()) {
            itemMap.values().forEach((itemStack) -> {
                player.getWorld().dropItem(player.getLocation(), itemStack);
            });
        }

    }

    public static void playSound(Player player, Sound sound, float pitch) {
        player.playSound(player.getLocation(), sound, 1.0F, pitch);
    }

    public static void clearInventory(Player player) {
        player.getInventory().clear();
        player.getInventory().setHelmet((ItemStack)null);
        player.getInventory().setChestplate((ItemStack)null);
        player.getInventory().setLeggings((ItemStack)null);
        player.getInventory().setBoots((ItemStack)null);
    }

    public static BukkitRunnable runTask(Player player, BukkitRunnable runnable) {
        return !player.isOnline() ? null : runnable;
    }

    public static int getUniquePlayerCount() {
        List<String> ips = new ArrayList();
        Iterator var1 = Bukkit.getOnlinePlayers().iterator();

        while(var1.hasNext()) {
            Player player = (Player)var1.next();
            if (!ips.contains(player.getAddress().getHostString())) {
                ips.add(player.getAddress().getHostString());
            }
        }

        return ips.size();
    }

    public boolean isPlayerNearby(Location loc, double rangex, double rangey, double rangez) {
        Iterator var8 = loc.getWorld().getNearbyEntities(loc, rangex, rangey, rangez).iterator();

        Entity entity;
        do {
            if (!var8.hasNext()) {
                return false;
            }

            entity = (Entity)var8.next();
        } while(!(entity instanceof Player));

        return true;
    }
}
